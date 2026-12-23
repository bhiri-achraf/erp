package com.erp.erp.user.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.user.dto.CreateUserDto;
import com.erp.erp.user.dto.UpdateRolesDto;
import com.erp.erp.user.dto.UserResponse;
import com.erp.erp.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public PageResponse<UserResponse> findAll(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestParam(required = false) String sort) {
        return userService.findAll(page, size, sort);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserDto request) {
        return userService.create(request);
    }

    @PutMapping("/{id}/roles")
    public UserResponse updateRoles(
            @PathVariable long id,
            @Valid @RequestBody UpdateRolesDto request,
            @CurrentUserId Long userId
            ){
        return userService.updateRoles(id, request, userId);
    }
}
