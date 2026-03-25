package com.interview.copilot.service.support;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.copilot.dto.InterviewMetricResponse;
import com.interview.copilot.dto.InterviewReportResponse;
import com.interview.copilot.entity.InterviewMessage;
import com.interview.copilot.entity.InterviewSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiInterviewAssistant {

    private final ObjectMapper objectMapper;

    @Value("${spring.ai.openai.base-url:https://example.com/v1}")
    private String baseUrl;

    @Value("${spring.ai.openai.api-key:demo-key}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model:gpt-4o-mini}")
    private String model;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public Optional<String> generateFollowUpQuestion(InterviewSession session,
                                                     List<InterviewMessage> messages,
                                                     int nextRound) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        String transcript = buildTranscript(messages);
        String prompt = """
                你是一名中文技术面试官，正在进行一场模拟面试。

                请基于下面信息，生成“下一轮追问问题”。
                要求：
                1. 只输出 JSON，不要输出 markdown，不要输出解释。
                2. JSON 结构必须是：{"question":"..."}
                3. 问题要像真实面试官提问，简洁、自然、有追问感。
                4. 要根据候选人刚才的回答继续深挖，避免重复之前已经问过的问题。
                5. 输出语言为中文。
                6. 单个问题长度控制在 20~60 字。

                面试配置：
                - 岗位方向：%s
                - 面试模式：%s
                - 难度：%s
                - 当前要生成的轮次：第 %d 轮

                当前对话记录：
                %s
                """.formatted(session.getJobType(), session.getInterviewMode(), session.getDifficulty(), nextRound, transcript);

        return chatForJson(prompt)
                .map(this::extractJsonObject)
                .flatMap(this::parseFollowUpQuestion);
    }

    public Optional<InterviewReportResponse> generateReport(InterviewSession session,
                                                            List<InterviewMessage> messages) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        String transcript = buildTranscript(messages);
        String prompt = """
                你是一名中文技术面试官，现在需要基于完整面试记录生成一份“结构化复盘报告”。

                请严格输出 JSON，不要输出 markdown，不要输出任何额外解释。
                JSON 结构必须为：
                {
                  "overallScore": 78,
                  "summary": "...",
                  "strengths": ["...", "...", "..."],
                  "weaknesses": ["...", "...", "..."],
                  "suggestions": ["...", "...", "..."],
                  "metrics": [
                    {"label": "表达能力", "score": 80, "comment": "..."},
                    {"label": "逻辑结构", "score": 78, "comment": "..."},
                    {"label": "技术深度", "score": 75, "comment": "..."},
                    {"label": "项目掌控感", "score": 82, "comment": "..."}
                  ]
                }

                要求：
                1. 所有内容必须为中文。
                2. 分数范围为 0~100 的整数。
                3. overallScore 要与各项表现基本一致。
                4. strengths / weaknesses / suggestions 各输出 3 条，简洁、具体、可执行。
                5. metrics 固定输出 4 项：表达能力、逻辑结构、技术深度、项目掌控感。
                6. summary 要像真实面试复盘总结，2~4 句。

                面试配置：
                - 岗位方向：%s
                - 面试模式：%s
                - 难度：%s
                - 总轮次：%s

                完整面试记录：
                %s
                """.formatted(
                session.getJobType(),
                session.getInterviewMode(),
                session.getDifficulty(),
                session.getTotalRounds(),
                transcript
        );

        return chatForJson(prompt)
                .map(this::extractJsonObject)
                .flatMap(this::parseReport);
    }

    private Optional<String> chatForJson(String prompt) {
        try {
            String endpoint = normalizeBaseUrl(baseUrl) + "/chat/completions";
            String body = objectMapper.writeValueAsString(new ChatCompletionRequest(
                    model,
                    List.of(
                            new ChatMessage("system", "你是一个严谨的中文 JSON 输出助手。请确保输出合法 JSON。"),
                            new ChatMessage("user", prompt)
                    ),
                    0.5
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(45))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("AI request failed: status={}, body={}", response.statusCode(), truncate(response.body()));
                return Optional.empty();
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            String content = extractContent(contentNode);
            if (content == null || content.isBlank()) {
                log.warn("AI response content is empty: {}", truncate(response.body()));
                return Optional.empty();
            }
            return Optional.of(content.trim());
        } catch (Exception e) {
            log.warn("AI request exception: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private boolean isConfigured() {
        if (apiKey == null || apiKey.isBlank() || "demo-key".equals(apiKey)) {
            return false;
        }
        if (baseUrl == null || baseUrl.isBlank()) {
            return false;
        }
        String lower = baseUrl.toLowerCase(Locale.ROOT);
        return !lower.contains("example.com");
    }

    private String normalizeBaseUrl(String raw) {
        String value = raw == null ? "" : raw.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private String buildTranscript(List<InterviewMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return "暂无对话记录";
        }
        return messages.stream()
                .map(message -> String.format("[%s][第%d轮] %s", message.getRole(), message.getRoundNo(), message.getContent()))
                .collect(Collectors.joining("\n"));
    }

    private String extractContent(JsonNode contentNode) {
        if (contentNode == null || contentNode.isMissingNode() || contentNode.isNull()) {
            return null;
        }
        if (contentNode.isTextual()) {
            return contentNode.asText();
        }
        if (contentNode.isArray()) {
            StringBuilder builder = new StringBuilder();
            for (JsonNode item : contentNode) {
                JsonNode textNode = item.path("text");
                if (textNode.isTextual()) {
                    if (!builder.isEmpty()) {
                        builder.append('\n');
                    }
                    builder.append(textNode.asText());
                }
            }
            return builder.toString();
        }
        return contentNode.toString();
    }

    private String extractJsonObject(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        return trimmed;
    }

    private Optional<String> parseFollowUpQuestion(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            String question = node.path("question").asText(null);
            if (question == null || question.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(question.trim());
        } catch (JsonProcessingException e) {
            log.warn("Parse follow-up question failed: {}", truncate(json));
            return Optional.empty();
        }
    }

    private Optional<InterviewReportResponse> parseReport(String json) {
        try {
            ReportPayload payload = objectMapper.readValue(json, ReportPayload.class);
            if (payload.overallScore == null || payload.summary == null || payload.summary.isBlank()) {
                return Optional.empty();
            }
            List<String> strengths = safeList(payload.strengths, List.of("表达自然", "项目主线清晰", "回答节奏稳定"));
            List<String> weaknesses = safeList(payload.weaknesses, List.of("技术细节深挖偏浅", "缺少量化结果", "设计权衡表达不足"));
            List<String> suggestions = safeList(payload.suggestions, List.of("补充项目优化前后对比数据", "准备 2~3 个设计权衡标准回答", "强化异常场景与高并发问题表达"));
            List<InterviewMetricResponse> metrics = payload.metrics == null || payload.metrics.isEmpty()
                    ? List.of(
                    new InterviewMetricResponse("表达能力", clampScore(payload.overallScore), "表达整体较顺畅"),
                    new InterviewMetricResponse("逻辑结构", clampScore(payload.overallScore - 2), "主线较清晰"),
                    new InterviewMetricResponse("技术深度", clampScore(payload.overallScore - 4), "技术细节可继续加强"),
                    new InterviewMetricResponse("项目掌控感", clampScore(payload.overallScore - 1), "项目表达具备一定主导感")
            )
                    : payload.metrics.stream()
                    .map(item -> new InterviewMetricResponse(
                            defaultText(item.label, "综合表现"),
                            clampScore(item.score == null ? payload.overallScore : item.score),
                            defaultText(item.comment, "表现稳定")
                    ))
                    .collect(Collectors.toList());

            return Optional.of(new InterviewReportResponse(
                    clampScore(payload.overallScore),
                    payload.summary.trim(),
                    strengths,
                    weaknesses,
                    suggestions,
                    metrics
            ));
        } catch (IOException e) {
            log.warn("Parse report failed: {}", truncate(json));
            return Optional.empty();
        }
    }

    private List<String> safeList(List<String> source, List<String> fallback) {
        if (source == null || source.isEmpty()) {
            return fallback;
        }
        return source.stream().filter(item -> item != null && !item.isBlank()).limit(3).collect(Collectors.toList());
    }

    private int clampScore(Integer score) {
        int value = score == null ? 75 : score;
        return Math.max(0, Math.min(100, value));
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private String truncate(String text) {
        if (text == null) {
            return null;
        }
        return text.length() <= 300 ? text : text.substring(0, 300) + "...";
    }

    private record ChatCompletionRequest(String model, List<ChatMessage> messages, Double temperature) {
    }

    private record ChatMessage(String role, String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ReportPayload {
        public Integer overallScore;
        public String summary;
        public List<String> strengths;
        public List<String> weaknesses;
        public List<String> suggestions;
        public List<MetricPayload> metrics;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class MetricPayload {
        public String label;
        public Integer score;
        public String comment;
    }
}
