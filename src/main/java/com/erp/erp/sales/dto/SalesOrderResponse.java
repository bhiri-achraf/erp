package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.SalesOrder;
import com.erp.erp.sales.entity.SalesStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record SalesOrderResponse(
        Long id,
        String number,
        SalesStatus status,
        Long customerId,
        String customerName,
        Long warehouseId,
        String warehouseName,
        LocalDate orderDate,
        LocalDate expectedDate,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal total,
        String notes,
        Instant confirmedAt,
        String createdBy,
        Instant createdAt,
        int lockVersion,
        List<SalesOrderLineResponse> lines
) {
    public static SalesOrderResponse from(SalesOrder order) {
        return new SalesOrderResponse(
                order.getId(),
                order.getNumber(),
                order.getStatus(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getWarehouse().getId(),
                order.getWarehouse().getName(),
                order.getOrderDate(),
                order.getExpectedDate(),
                order.getSubtotal(),
                order.getTaxTotal(),
                order.getTotal(),
                order.getNotes(),
                order.getConfirmedAt(),
                order.getCreatedBy().getFullName(),
                order.getCreatedAt(),
                order.getLockVersion(),
                order.getLines().stream().map(SalesOrderLineResponse::from).toList()
        );
    }
}