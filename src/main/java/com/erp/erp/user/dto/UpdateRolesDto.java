package com.erp.erp.user.dto;

import com.erp.erp.user.entity.UserRole;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record UpdateRolesDto(
        @NotEmpty Set<UserRole> roles
        ) {
}
