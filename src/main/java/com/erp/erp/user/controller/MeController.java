package com.erp.erp.user.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.user.dto.UserResponse;
import com.erp.erp.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MeController
{
    private final UserService userService;

    @GetMapping
    public UserResponse me(@CurrentUserId long userId){
        return userService.findById(userId);
    }
}
