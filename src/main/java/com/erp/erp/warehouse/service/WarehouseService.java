package com.erp.erp.warehouse.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.warehouse.dto.WarehouseRequest;
import com.erp.erp.warehouse.dto.WarehouseResponse;
import com.erp.erp.warehouse.entity.Warehouse;
import com.erp.erp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.erp.erp.common.text.Texts.textOrNull;
import static com.erp.erp.common.text.Texts.upperOrNull;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WarehouseService {


    private final WarehouseRepository warehouseRepository;


    public List<WarehouseResponse> findAll() {
        return warehouseRepository.findAll(Sort.by("name")).stream()
                .map(WarehouseResponse::from)
                .toList();
    }



    @Transactional
    public WarehouseResponse create(WarehouseRequest request) {
        if (warehouseRepository.existsByCode(upperOrNull(request.code()))) {
            throw new ConflictException("Warehouse code already exists");
        }
        Warehouse warehouse = new Warehouse();
        apply(warehouse, request);
        return WarehouseResponse.from(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warehouse not found"));
        if (warehouseRepository.existsByCodeAndIdNot(upperOrNull(request.code()), id)) {
            throw new ConflictException("Warehouse code already exists");
        }
        apply(warehouse, request);
        return WarehouseResponse.from(warehouse);
    }

    private void apply(Warehouse warehouse, WarehouseRequest request) {
        warehouse.setCode(upperOrNull(request.code()));
        warehouse.setName(request.name().trim());
        warehouse.setAddress(textOrNull(request.address()));
        warehouse.setCity(textOrNull(request.city()));
        warehouse.setActive(request.active());
    }



}
