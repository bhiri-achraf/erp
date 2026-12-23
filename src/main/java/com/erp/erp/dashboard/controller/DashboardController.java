package com.erp.erp.dashboard.controller;

import com.erp.erp.dashboard.dto.MoneyOverview;
import com.erp.erp.dashboard.dto.WorkOverview;
import com.erp.erp.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/money")
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public MoneyOverview money() {
        return dashboardService.money();
    }

    @GetMapping("/work")
    public WorkOverview work() {
        return dashboardService.work();
    }
}
