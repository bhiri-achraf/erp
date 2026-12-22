package com.erp.erp.sequence.service;

import com.erp.erp.sequence.repository.NumberSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class NumberSequenceService {
    private final NumberSequenceRepository numberSequenceRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public String next(String code) {
        return numberSequenceRepository.findByCode(code)
                .orElseThrow(() -> new IllegalStateException("No number sequence for " + code))
                .take(LocalDate.now().getYear());
    }
}
