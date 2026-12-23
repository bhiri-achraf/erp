package com.erp.erp.accounting.controller;

import com.erp.erp.accounting.dto.TrialBalanceResponse;
import com.erp.erp.accounting.service.TrialBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/trial-balance")
@RequiredArgsConstructor
public class TrialBalanceController {
    private final TrialBalanceService trialBalanceService;

    @GetMapping
    public TrialBalanceResponse find(@RequestParam(required = false) LocalDate date) {
        return trialBalanceService.find(date);
    }
}
