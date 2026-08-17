package com.example.job_application_tracker.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
}