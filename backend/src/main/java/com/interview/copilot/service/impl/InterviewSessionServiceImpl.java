package com.interview.copilot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interview.copilot.dto.*;
import com.interview.copilot.entity.InterviewMessage;
import com.interview.copilot.entity.InterviewReport;
import com.interview.copilot.entity.InterviewSession;
import com.interview.copilot.mapper.InterviewMessageMapper;
import com.interview.copilot.mapper.InterviewReportMapper;
import com.interview.copilot.mapper.InterviewSessionMapper;
import com.interview.copilot.service.InterviewSessionService;
import com.interview.copilot.service.support.AiInterviewAssistant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewSessionServiceImpl implements InterviewSessionService {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String LIST_SEPARATOR = "||";
    private static final String METRIC_SEPARATOR = "##";
    private static final String METRIC_FIELD_SEPARATOR = "~~";

    private final InterviewSessionMapper interviewSessionMapper;
    private final InterviewMessageMapper interviewMessageMapper;
    private final InterviewReportMapper interviewReportMapper;
    private final AiInterviewAssistant aiInterviewAssistant;

    @Override
    @Transactional
    public InterviewSessionCreateResponse createSession(CreateInterviewSessionRequest request) {
        LocalDateTime now = LocalDateTime.now();

        InterviewSession session = new InterviewSession();
        session.setUserId(request.getUserId() == null ? 1L : request.getUserId());
        session.setJobType(request.getJobType());
        session.setInterviewMode(request.getInterviewMode());
        session.setDifficulty(request.getDifficulty());
        session.setTotalRounds(request.getTotalRounds());
        session.setCurrentRound(0);
        session.setStatus("IN_PROGRESS");
        session.setStartedAt(now);
        session.setCreatedAt(now);
        session.setUpdatedAt(now);

        interviewSessionMapper.insert(session);
        return new InterviewSessionCreateResponse(session.getId(), session.getStatus());
    }

    @Override
    @Transactional
    public InterviewQuestionResponse startSession(Long sessionId) {
        InterviewSession session = getSession(sessionId);
        List<InterviewMessage> messages = getMessages(sessionId);

        if (messages.isEmpty()) {
            InterviewMessage firstMessage = buildMessage(sessionId, "AI", 1, buildOpeningQuestion(session.getInterviewMode()), "QUESTION");
            interviewMessageMapper.insert(firstMessage);
            session.setCurrentRound(1);
            session.setUpdatedAt(LocalDateTime.now());
            interviewSessionMapper.updateById(session);
            messages = List.of(firstMessage);
        }

        InterviewMessage firstMessage = messages.get(0);
        return new InterviewQuestionResponse(firstMessage.getRoundNo(), firstMessage.getContent(), false);
    }

    @Override
    @Transactional
    public InterviewQuestionResponse reply(Long sessionId, ReplyInterviewRequest request) {
        InterviewSession session = getSession(sessionId);

        if ("FINISHED".equals(session.getStatus())) {
            return new InterviewQuestionResponse(
                    session.getCurrentRound(),
                    "本场面试已结束，请直接查看复盘报告。",
                    true
            );
        }

        List<InterviewMessage> messages = getMessages(sessionId);
        int answerRound = countUserMessages(messages) + 1;
        InterviewMessage userMessage = buildMessage(sessionId, "USER", answerRound, request.getAnswer(), "ANSWER");
        interviewMessageMapper.insert(userMessage);
        messages.add(userMessage);

        if (answerRound >= session.getTotalRounds()) {
            String closing = "本场面试到这里结束，接下来为你生成复盘报告。";
            interviewMessageMapper.insert(buildMessage(sessionId, "AI", answerRound, closing, "SUMMARY"));
            markFinished(session, messages);
            return new InterviewQuestionResponse(answerRound, closing, true);
        }

        int nextRound = answerRound + 1;
        String nextQuestion = aiInterviewAssistant
                .generateFollowUpQuestion(session, messages, nextRound)
                .orElseGet(() -> buildFollowUpQuestion(session.getInterviewMode(), answerRound));

        interviewMessageMapper.insert(buildMessage(sessionId, "AI", nextRound, nextQuestion, "FOLLOW_UP"));

        session.setCurrentRound(nextRound);
        session.setUpdatedAt(LocalDateTime.now());
        interviewSessionMapper.updateById(session);

        return new InterviewQuestionResponse(nextRound, nextQuestion, false);
    }

    @Override
    @Transactional
    public FinishInterviewResponse finish(Long sessionId) {
        InterviewSession session = getSession(sessionId);
        List<InterviewMessage> messages = getMessages(sessionId);
        markFinished(session, messages);
        return new FinishInterviewResponse(sessionId, true);
    }

    @Override
    @Transactional
    public InterviewReportResponse getReport(Long sessionId) {
        InterviewSession session = getSession(sessionId);
        InterviewReport report = getStoredReport(sessionId);
        if (report == null) {
            report = buildAndSaveReport(session, getMessages(sessionId));
        }
        return toReportResponse(report);
    }

    @Override
    public List<InterviewHistoryItemResponse> listHistory(Long userId) {
        return interviewSessionMapper.selectList(
                        new LambdaQueryWrapper<InterviewSession>()
                                .eq(InterviewSession::getUserId, userId)
                                .orderByDesc(InterviewSession::getCreatedAt)
                ).stream()
                .map(this::toHistoryItem)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InterviewHistoryDetailResponse historyDetail(Long sessionId) {
        InterviewSession session = getSession(sessionId);
        InterviewReportResponse report = getReport(sessionId);

        InterviewHistorySessionInfoResponse sessionInfo = new InterviewHistorySessionInfoResponse(
                session.getId(),
                session.getJobType(),
                session.getInterviewMode(),
                session.getDifficulty(),
                session.getStatus(),
                report.getOverallScore(),
                formatDuration(session),
                formatDateTime(session.getCreatedAt())
        );

        List<InterviewMessageResponse> messages = getMessages(sessionId).stream()
                .map(message -> new InterviewMessageResponse(
                        message.getRole(),
                        message.getRoundNo(),
                        message.getContent(),
                        formatDateTime(message.getCreatedAt())
                ))
                .collect(Collectors.toList());

        return new InterviewHistoryDetailResponse(sessionInfo, messages, report);
    }

    private InterviewSession getSession(Long sessionId) {
        InterviewSession session = interviewSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("未找到对应的面试会话: " + sessionId);
        }
        return session;
    }

    private List<InterviewMessage> getMessages(Long sessionId) {
        return interviewMessageMapper.selectList(
                new LambdaQueryWrapper<InterviewMessage>()
                        .eq(InterviewMessage::getSessionId, sessionId)
                        .orderByAsc(InterviewMessage::getCreatedAt)
                        .orderByAsc(InterviewMessage::getId)
        );
    }

    private InterviewMessage buildMessage(Long sessionId, String role, int roundNo, String content, String messageType) {
        InterviewMessage message = new InterviewMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setRoundNo(roundNo);
        message.setContent(content);
        message.setMessageType(messageType);
        message.setCreatedAt(LocalDateTime.now());
        return message;
    }

    private int countUserMessages(List<InterviewMessage> messages) {
        return (int) messages.stream().filter(message -> "USER".equals(message.getRole())).count();
    }

    private void markFinished(InterviewSession session, List<InterviewMessage> messages) {
        session.setStatus("FINISHED");
        if (session.getEndedAt() == null) {
            session.setEndedAt(LocalDateTime.now());
        }
        session.setUpdatedAt(LocalDateTime.now());
        interviewSessionMapper.updateById(session);

        if (getStoredReport(session.getId()) == null) {
            buildAndSaveReport(session, messages);
        }
    }

    private InterviewHistoryItemResponse toHistoryItem(InterviewSession session) {
        InterviewReport report = getStoredReport(session.getId());
        if (report == null) {
            report = buildAndSaveReport(session, getMessages(session.getId()));
        }

        InterviewReportResponse response = toReportResponse(report);
        return new InterviewHistoryItemResponse(
                session.getId(),
                session.getJobType(),
                session.getInterviewMode(),
                session.getDifficulty(),
                response.getOverallScore(),
                formatDuration(session),
                formatDateTime(session.getCreatedAt()),
                response.getStrengths()
        );
    }

    private InterviewReport getStoredReport(Long sessionId) {
        return interviewReportMapper.selectOne(
                new LambdaQueryWrapper<InterviewReport>()
                        .eq(InterviewReport::getSessionId, sessionId)
                        .last("LIMIT 1")
        );
    }

    private InterviewReport buildAndSaveReport(InterviewSession session, List<InterviewMessage> messages) {
        InterviewReportResponse response = aiInterviewAssistant.generateReport(session, messages)
                .orElseGet(() -> buildRuleBasedReport(session, messages));

        InterviewReport report = new InterviewReport();
        report.setSessionId(session.getId());
        report.setOverallScore(response.getOverallScore());
        report.setSummary(response.getSummary());
        report.setStrengths(joinList(response.getStrengths()));
        report.setWeaknesses(joinList(response.getWeaknesses()));
        report.setSuggestions(joinList(response.getSuggestions()));
        report.setMetrics(joinMetrics(response.getMetrics()));
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());

        InterviewReport existingReport = getStoredReport(session.getId());
        if (existingReport == null) {
            interviewReportMapper.insert(report);
            return report;
        }

        report.setId(existingReport.getId());
        report.setCreatedAt(existingReport.getCreatedAt());
        report.setUpdatedAt(LocalDateTime.now());
        interviewReportMapper.updateById(report);
        return report;
    }

    private InterviewReportResponse buildRuleBasedReport(InterviewSession session, List<InterviewMessage> messages) {
        int answeredRounds = countUserMessages(messages);
        int baseScore = Math.min(92, 70 + answeredRounds * 3 + ("HARD".equals(session.getDifficulty()) ? 2 : 0));

        List<InterviewMetricResponse> metrics = List.of(
                new InterviewMetricResponse("表达能力", Math.min(baseScore + 4, 95), "表达整体顺畅，建议继续强化重点信息密度"),
                new InterviewMetricResponse("逻辑结构", Math.min(baseScore + 1, 93), "主线较清晰，仍可进一步收紧结构"),
                new InterviewMetricResponse("技术深度", Math.max(baseScore - 3, 72), "技术细节与设计取舍可以继续加强"),
                new InterviewMetricResponse("项目掌控感", Math.min(baseScore + 2, 94), "具备一定主导感，建议补充更多量化结果")
        );

        return new InterviewReportResponse(
                baseScore,
                "整体表达较流畅，项目主线比较清晰，能够围绕职责与结果展开回答，但在技术深挖、设计权衡和量化指标方面还有提升空间。",
                List.of("表达自然", "项目主线清晰", "回答节奏稳定"),
                List.of("技术细节深挖偏浅", "缺少量化结果", "设计权衡表达不足"),
                List.of("补充项目优化前后对比数据", "准备 2~3 个设计权衡标准回答", "强化异常场景与高并发问题表达"),
                metrics
        );
    }

    private InterviewReportResponse toReportResponse(InterviewReport report) {
        return new InterviewReportResponse(
                report.getOverallScore(),
                report.getSummary(),
                splitList(report.getStrengths()),
                splitList(report.getWeaknesses()),
                splitList(report.getSuggestions()),
                splitMetrics(report.getMetrics())
        );
    }

    private String buildOpeningQuestion(String mode) {
        return switch (mode) {
            case "SELF_INTRO" -> "请先做一个 1 分钟左右的自我介绍，并突出你最有代表性的项目经历。";
            case "PROJECT_DEEP_DIVE" -> "请你挑一个最有代表性的项目，按背景、目标、职责和结果完整介绍一下。";
            case "FULL_SIMULATION" -> "我们从正式面试开始。先简单介绍一下你自己，并讲讲你最近做过的一个项目。";
            default -> "请先做一个简短的自我介绍，并重点讲一下你最近做过的项目。";
        };
    }

    private String buildFollowUpQuestion(String mode, int answeredRounds) {
        List<String> questions = switch (mode) {
            case "SELF_INTRO" -> List.of(
                    "如果让我继续追问，你觉得你刚才介绍里最能体现个人能力的点是什么？",
                    "你提到的优势里，哪一个是通过真实项目验证过的？请给我一个具体例子。",
                    "如果面试官只允许你再补充一句，你最想让他记住你什么？"
            );
            case "PROJECT_DEEP_DIVE" -> List.of(
                    "你刚才讲了项目背景，那这个项目当时最核心的业务难点是什么？",
                    "如果继续深挖，你负责的模块为什么要这样设计？有没有做过方案权衡？",
                    "如果线上流量突然翻倍，你现在这套方案最先可能出现的瓶颈在哪里？",
                    "这个项目里有没有你亲自推动过的优化点？请讲一下数据上的变化。"
            );
            case "FULL_SIMULATION" -> List.of(
                    "除了项目描述本身，我还想知道你在团队协作中承担了什么角色？",
                    "如果我让你复盘这次项目经历，你觉得最值得展开讲的技术挑战是什么？",
                    "那我们换个角度，如果让你重新做一遍这个项目，你会优先改哪一部分设计？"
            );
            default -> List.of(
                    "你能再展开讲一下你在这个项目里最核心的职责吗？",
                    "如果继续深挖，这里最关键的技术挑战是什么？"
            );
        };

        return questions.get((answeredRounds - 1) % questions.size());
    }

    private String formatDuration(InterviewSession session) {
        LocalDateTime startTime = session.getStartedAt() != null ? session.getStartedAt() : session.getCreatedAt();
        LocalDateTime endTime = session.getEndedAt() != null ? session.getEndedAt() : LocalDateTime.now();
        long minutes = Math.max(1, Duration.between(startTime, endTime).toMinutes());
        return minutes + " 分钟";
    }

    private String formatDateTime(LocalDateTime time) {
        return time == null ? null : time.format(DATETIME_FORMATTER);
    }

    private String joinList(List<String> items) {
        return items.stream()
                .filter(Objects::nonNull)
                .map(this::escape)
                .collect(Collectors.joining(LIST_SEPARATOR));
    }

    private List<String> splitList(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(java.util.regex.Pattern.quote(LIST_SEPARATOR), -1))
                .filter(item -> !item.isBlank())
                .map(this::unescape)
                .collect(Collectors.toList());
    }

    private String joinMetrics(List<InterviewMetricResponse> metrics) {
        return metrics.stream()
                .map(metric -> escape(metric.getLabel()) + METRIC_FIELD_SEPARATOR + metric.getScore() + METRIC_FIELD_SEPARATOR + escape(metric.getComment()))
                .collect(Collectors.joining(METRIC_SEPARATOR));
    }

    private List<InterviewMetricResponse> splitMetrics(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(java.util.regex.Pattern.quote(METRIC_SEPARATOR), -1))
                .filter(item -> !item.isBlank())
                .map(item -> item.split(java.util.regex.Pattern.quote(METRIC_FIELD_SEPARATOR), -1))
                .filter(parts -> parts.length >= 3)
                .map(parts -> new InterviewMetricResponse(unescape(parts[0]), Integer.parseInt(parts[1]), unescape(parts[2])))
                .collect(Collectors.toList());
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace(LIST_SEPARATOR, "\\list\\")
                .replace(METRIC_SEPARATOR, "\\metric\\")
                .replace(METRIC_FIELD_SEPARATOR, "\\field\\");
    }

    private String unescape(String value) {
        return value.replace("\\field\\", METRIC_FIELD_SEPARATOR)
                .replace("\\metric\\", METRIC_SEPARATOR)
                .replace("\\list\\", LIST_SEPARATOR)
                .replace("\\\\", "\\");
    }
}
