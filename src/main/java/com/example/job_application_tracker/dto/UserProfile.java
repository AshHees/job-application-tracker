package com.example.job_application_tracker.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfile {
    private String username;
    private LocalDateTime createdAt;
}
