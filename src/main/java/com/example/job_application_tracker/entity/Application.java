package com.example.job_application_tracker.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Application {
    private Long id;
    private Long userId;
    private String companyName;
    private String position;
    private String location;
    private String channel;
    private String salary;
    private String status;
    private LocalDate appliedAt;
    private LocalDateTime nextInterviewTime;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
