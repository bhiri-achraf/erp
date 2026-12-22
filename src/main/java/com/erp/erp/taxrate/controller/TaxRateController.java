package com.erp.erp.taxrate.controller;

import com.erp.erp.taxrate.dto.CreateTaxRate;
import com.erp.erp.taxrate.dto.TaxRateResponse;
import com.erp.erp.taxrate.repository.TaxRateRepository;
import com.erp.erp.taxrate.service.TaxRateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tax-rates")
@RequiredArgsConstructor
public class TaxRateController {

    private final TaxRateService taxRateService;

    @GetMapping
    List<TaxRateResponse> findAll(){
        return taxRateService.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaxRateResponse create(@Valid @RequestBody CreateTaxRate createTaxRate){
        return taxRateService.create(createTaxRate);
    }
}
