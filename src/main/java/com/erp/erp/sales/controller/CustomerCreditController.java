package com.erp.erp.sales.controller;

import com.erp.erp.sales.dto.CustomerCredit;
import com.erp.erp.sales.service.CustomerCreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/partners/{id}/credit")
@RequiredArgsConstructor
public class CustomerCreditController {

    private final CustomerCreditService customerCreditService;

    @GetMapping
    public CustomerCredit findOne(@PathVariable Long id) {
        return customerCreditService.findOne(id);
    }
}
