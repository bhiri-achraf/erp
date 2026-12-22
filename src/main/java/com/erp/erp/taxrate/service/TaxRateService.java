package com.erp.erp.taxrate.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.taxrate.dto.CreateTaxRate;
import com.erp.erp.taxrate.dto.TaxRateResponse;
import com.erp.erp.taxrate.entity.TaxRate;
import com.erp.erp.taxrate.repository.TaxRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaxRateService {
    private final TaxRateRepository taxRateRepository;

    public List<TaxRateResponse> findAll(){
        return taxRateRepository.findAll(Sort.by("rate").descending()).stream()
                .map(TaxRateResponse::from)
                .toList();
    }

    @Transactional
    public TaxRateResponse create(CreateTaxRate request){
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if(taxRateRepository.existsByCode(code)){
            throw new ConflictException("Tax Code already exists");
        }
        TaxRate  taxRate = new TaxRate();
        taxRate.setCode(code);
        taxRate.setName(request.name().trim());
        taxRate.setRate(request.rate());
        return TaxRateResponse.from(taxRateRepository.save(taxRate));
    }
}
