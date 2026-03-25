package com.interview.copilot.controller;

import com.interview.copilot.common.ApiResponse;
import com.interview.copilot.dto.InterviewHistoryDetailResponse;
import com.interview.copilot.dto.InterviewHistoryItemResponse;
import com.interview.copilot.service.InterviewSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interview/history")
@RequiredArgsConstructor
public class InterviewHistoryController {

    private final InterviewSessionService interviewSessionService;

    @GetMapping("/list")
    public ApiResponse<List<InterviewHistoryItemResponse>> list(@RequestParam Long userId) {
        return ApiResponse.success(interviewSessionService.listHistory(userId));
    }

    @GetMapping("/{sessionId}")
    public ApiResponse<InterviewHistoryDetailResponse> detail(@PathVariable Long sessionId) {
        return ApiResponse.success(interviewSessionService.historyDetail(sessionId));
    }
}
