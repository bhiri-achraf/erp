package com.erp.erp.user.dto;

import com.erp.erp.user.entity.User;
import com.erp.erp.user.entity.UserRole;

import java.time.Instant;
import java.util.Set;

public record UserResponse(
        long id,
        String email,

        String fullName,
        boolean active,
        Instant lastLoginAt,
        Set<UserRole> roles
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.isActive(),
                user.getLastLoginAt(),
                user.getRoles()
        );
    }
}
