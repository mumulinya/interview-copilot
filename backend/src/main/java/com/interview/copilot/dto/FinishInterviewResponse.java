package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinishInterviewResponse {
    private Long sessionId;
    private Boolean finished;
}
