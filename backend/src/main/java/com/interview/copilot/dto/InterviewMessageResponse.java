package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewMessageResponse {
    private String role;
    private Integer roundNo;
    private String content;
    private String createdAt;
}
