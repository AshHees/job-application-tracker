package com.example.job_application_tracker.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ApplicationRequest {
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
}
