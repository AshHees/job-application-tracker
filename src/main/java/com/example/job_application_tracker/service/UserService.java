package com.example.job_application_tracker.service;

import com.example.job_application_tracker.dto.UserProfile;
import com.example.job_application_tracker.mapper.UserMapper;
import com.example.job_application_tracker.exception.NotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.job_application_tracker.util.JwtUtil;
import com.example.job_application_tracker.entity.User;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public void register(String username, String password) {
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("username already exists");
        }
        userMapper.insert(username, passwordEncoder.encode(password));
    }
    public String login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("username or password error");
        }
        return JwtUtil.createToken(user.getId(), user.getUsername());
    }

    public UserProfile profile(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new NotFoundException("user not found");
        }
        UserProfile profile = new UserProfile();
        profile.setUsername(user.getUsername());
        profile.setCreatedAt(user.getCreatedAt());
        return profile;
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("new password cannot be empty");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new NotFoundException("user not found");
        }
        if (oldPassword == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("old password error");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(newPassword));
    }

}
