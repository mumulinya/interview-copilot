package com.interview.copilot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewHistoryDetailResponse {
    private InterviewHistorySessionInfoResponse sessionInfo;
    private List<InterviewMessageResponse> messages;
    private InterviewReportResponse report;
}
