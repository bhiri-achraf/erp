package com.erp.erp.units.service;

import com.erp.erp.units.dto.UnitResponse;
import com.erp.erp.units.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UnitService {

    private final UnitRepository unitRepository;

    public List<UnitResponse> findAll() {
        return unitRepository.findAll(Sort.by("name")).stream()
                .map(UnitResponse::from)
                .toList();
    }
}
