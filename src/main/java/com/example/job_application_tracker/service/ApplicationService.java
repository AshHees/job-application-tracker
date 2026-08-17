package com.example.job_application_tracker.service;

import com.example.job_application_tracker.dto.PageResult;
import com.example.job_application_tracker.dto.StatusCount;
import com.example.job_application_tracker.entity.Application;
import com.example.job_application_tracker.exception.NotFoundException;
import com.example.job_application_tracker.mapper.ApplicationMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationMapper applicationMapper;

    public ApplicationService(ApplicationMapper applicationMapper) {
        this.applicationMapper = applicationMapper;
    }

    public Long create(Application application) {
        applicationMapper.insert(application);
        return application.getId();
    }

    public Application getById(Long id, Long userId) {
        Application application = applicationMapper.findById(id);
        if (application == null || !userId.equals(application.getUserId())) {
            throw new NotFoundException("application not found");
        }
        return application;
    }

    public PageResult<Application> page(Long userId, String status, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<Application> list = applicationMapper.search(userId, status, keyword, offset, size);
        long total = applicationMapper.count(userId, status, keyword);
        PageResult<Application> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        return result;
    }

    public List<StatusCount> stats(Long userId) {
        return applicationMapper.countByStatus(userId);
    }

    public List<Application> upcoming(Long userId, int days) {
        if (days <= 0) {
            days = 3;
        }
        return applicationMapper.findUpcoming(userId, days);
    }

    public void update(Long id, Long userId, Application application) {
        getById(id, userId);
        application.setId(id);
        applicationMapper.update(application);
    }

    public void delete(Long id, Long userId) {
        getById(id, userId);
        applicationMapper.delete(id);
    }
}
