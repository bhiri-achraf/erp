package com.erp.erp.employee.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record TerminateRequest(
        @NotNull LocalDate terminationDate
        ) {
}
