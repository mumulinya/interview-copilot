package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InterviewQuestionResponse {
    private Integer roundNo;
    private String question;
    private Boolean finished;
}
