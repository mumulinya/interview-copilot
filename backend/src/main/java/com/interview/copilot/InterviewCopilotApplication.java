package com.interview.copilot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.interview.copilot.mapper")
@SpringBootApplication
public class InterviewCopilotApplication {
    public static void main(String[] args) {
        SpringApplication.run(InterviewCopilotApplication.class, args);
    }
}
