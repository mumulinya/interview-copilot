package com.interview.copilot.controller;

import com.interview.copilot.common.ApiResponse;
import com.interview.copilot.dto.*;
import com.interview.copilot.service.InterviewSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interview/session")
@RequiredArgsConstructor
public class InterviewSessionController {

    private final InterviewSessionService interviewSessionService;

    @PostMapping("/create")
    public ApiResponse<InterviewSessionCreateResponse> create(@RequestBody @Valid CreateInterviewSessionRequest request) {
        return ApiResponse.success(interviewSessionService.createSession(request));
    }

    @PostMapping("/{sessionId}/start")
    public ApiResponse<InterviewQuestionResponse> start(@PathVariable Long sessionId) {
        return ApiResponse.success(interviewSessionService.startSession(sessionId));
    }

    @PostMapping("/{sessionId}/reply")
    public ApiResponse<InterviewQuestionResponse> reply(@PathVariable Long sessionId,
                                                        @RequestBody @Valid ReplyInterviewRequest request) {
        return ApiResponse.success(interviewSessionService.reply(sessionId, request));
    }

    @PostMapping("/{sessionId}/finish")
    public ApiResponse<FinishInterviewResponse> finish(@PathVariable Long sessionId) {
        return ApiResponse.success(interviewSessionService.finish(sessionId));
    }

    @GetMapping("/{sessionId}/report")
    public ApiResponse<InterviewReportResponse> report(@PathVariable Long sessionId) {
        return ApiResponse.success(interviewSessionService.getReport(sessionId));
    }
}
