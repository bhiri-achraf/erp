package com.erp.erp.department.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.department.dto.DepartmentRequest;
import com.erp.erp.department.dto.DepartmentResponse;
import com.erp.erp.department.entity.Department;
import com.erp.erp.department.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentService {
    private static final Map<String,String> SORTABLE = Map.of(
            "code","code",
            "name","name"
    );
    private final DepartmentRepository departmentRepository;

    public PageResponse<DepartmentResponse> findAll(int page,int size,String sort){
        Pageable pageable = Paging.of(page,size,sort,SORTABLE, Sort.by("name"));
        return PageResponse.from(departmentRepository.findAll(pageable).map(DepartmentResponse::from));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest departmentRequest){
        String code = departmentRequest.code().trim().toUpperCase(Locale.ROOT);
        if(departmentRepository.existsByCode(code)){
            throw new ConflictException("Department code already exists");

        }
        Department department = new Department();
        department.setCode(code);
        department.setName(departmentRequest.name().trim());
        if(departmentRequest.parentId() != null){
            department.setParent(getOrThrow(departmentRequest.parentId()));
        }
        departmentRepository.save(department);
        return DepartmentResponse.from(department);

    }

    @Transactional
    public DepartmentResponse update(Long id,DepartmentRequest request){
        Department department = getOrThrow(id);
        Department parent = request.parentId() == null ? null : getOrThrow(request.parentId());
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if(departmentRepository.existsByCodeAndIdNot(code, id)){
            throw new ConflictException("Department code already exists");
        }
        checkNotInside(department,parent);

        department.setCode(code);
        department.setName((request.name().trim()));
        department.setParent(parent);
        return DepartmentResponse.from(departmentRepository.save(department));
    }

    private Department getOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found"));
    }
    private void checkNotInside(Department department, Department parent) {
        Department current = parent;
        while (current != null) {
            if (current.getId().equals(department.getId())) {
                throw new ConflictException("A department cannot be inside itself or its sub-departments");
            }
            current = current.getParent();
        }
    }
}
