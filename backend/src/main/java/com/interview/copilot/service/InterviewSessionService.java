package com.interview.copilot.service;

import com.interview.copilot.dto.*;

import java.util.List;

public interface InterviewSessionService {
    InterviewSessionCreateResponse createSession(CreateInterviewSessionRequest request);
    InterviewQuestionResponse startSession(Long sessionId);
    InterviewQuestionResponse reply(Long sessionId, ReplyInterviewRequest request);
    FinishInterviewResponse finish(Long sessionId);
    InterviewReportResponse getReport(Long sessionId);
    List<InterviewHistoryItemResponse> listHistory(Long userId);
    InterviewHistoryDetailResponse historyDetail(Long sessionId);
}
