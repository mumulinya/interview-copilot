package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InterviewSessionCreateResponse {
    private Long sessionId;
    private String status;
}
