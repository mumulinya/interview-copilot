package com.interview.copilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateInterviewSessionRequest {
    @NotNull
    private Long userId = 1L;
    @NotBlank
    private String jobType;
    @NotBlank
    private String interviewMode;
    @NotBlank
    private String difficulty;
    @NotNull
    private Integer totalRounds;
}
