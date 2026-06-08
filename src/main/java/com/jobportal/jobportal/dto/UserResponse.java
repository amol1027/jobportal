package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.model.Role;
import com.jobportal.jobportal.model.User;
import java.time.LocalDateTime;

public record UserResponse(Long id, String name, String email, Role role, String phone, LocalDateTime createdAt) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                user.getCreatedAt());
    }
}
