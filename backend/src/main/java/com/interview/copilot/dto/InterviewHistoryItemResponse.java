package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewHistoryItemResponse {
    private Long sessionId;
    private String jobType;
    private String interviewMode;
    private String difficulty;
    private Integer overallScore;
    private String duration;
    private String createdAt;
    private List<String> highlights;
}
