package com.interview.copilot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_report")
public class InterviewReport {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private Integer overallScore;
    private String summary;
    private String strengths;
    private String weaknesses;
    private String suggestions;
    private String metrics;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
