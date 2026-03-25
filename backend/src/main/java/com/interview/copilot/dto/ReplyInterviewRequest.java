package com.interview.copilot.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReplyInterviewRequest {
    @NotBlank
    private String answer;
}
