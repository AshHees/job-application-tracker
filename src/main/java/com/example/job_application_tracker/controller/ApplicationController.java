package com.example.job_application_tracker.controller;

import com.example.job_application_tracker.dto.ApplicationRequest;
import com.example.job_application_tracker.dto.PageResult;
import com.example.job_application_tracker.dto.StatusCount;
import com.example.job_application_tracker.entity.Application;
import com.example.job_application_tracker.service.ApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<Long> create(@RequestBody ApplicationRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        Application application = new Application();
        application.setUserId(userId);
        application.setCompanyName(request.getCompanyName());
        application.setPosition(request.getPosition());
        application.setLocation(request.getLocation());
        application.setChannel(request.getChannel());
        application.setSalary(request.getSalary());
        application.setStatus(request.getStatus() == null ? "SCREENING" : request.getStatus());
        application.setAppliedAt(request.getAppliedAt());
        application.setNextInterviewTime(request.getNextInterviewTime());
        application.setNote(request.getNote());
        return ResponseEntity.ok(applicationService.create(application));
    }

    @GetMapping
    public ResponseEntity<PageResult<Application>> list(
            HttpServletRequest httpRequest,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return ResponseEntity.ok(applicationService.page(userId, status, keyword, page, size));
    }

    @GetMapping("/stats")
    public ResponseEntity<List<StatusCount>> stats(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return ResponseEntity.ok(applicationService.stats(userId));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<Application>> upcoming(
            HttpServletRequest httpRequest,
            @RequestParam(defaultValue = "3") int days) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return ResponseEntity.ok(applicationService.upcoming(userId, days));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getById(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return ResponseEntity.ok(applicationService.getById(id, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody ApplicationRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        Application application = new Application();
        application.setUserId(userId);
        application.setCompanyName(request.getCompanyName());
        application.setPosition(request.getPosition());
        application.setLocation(request.getLocation());
        application.setChannel(request.getChannel());
        application.setSalary(request.getSalary());
        application.setStatus(request.getStatus());
        application.setAppliedAt(request.getAppliedAt());
        application.setNextInterviewTime(request.getNextInterviewTime());
        application.setNote(request.getNote());
        applicationService.update(id, userId, application);
        return ResponseEntity.ok("update success");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        applicationService.delete(id, userId);
        return ResponseEntity.ok("delete success");
    }
}
