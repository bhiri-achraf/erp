package com.erp.erp.department.dto;

import com.erp.erp.department.entity.Department;

public record DepartmentResponse(
        Long id,
        String code,
        String name,
        Long parentId,
        String parentName,
        boolean active
) {
    public static DepartmentResponse from(Department department) {
        Department parent = department.getParent();
        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName(),
                parent == null ? null : parent.getId(),
                parent == null ? null : parent.getName(),
                department.isActive()
        );
    }
}
