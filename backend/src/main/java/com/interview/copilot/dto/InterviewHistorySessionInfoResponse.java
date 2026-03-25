package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewHistorySessionInfoResponse {
    private Long sessionId;
    private String jobType;
    private String interviewMode;
    private String difficulty;
    private String status;
    private Integer overallScore;
    private String duration;
    private String createdAt;
}
