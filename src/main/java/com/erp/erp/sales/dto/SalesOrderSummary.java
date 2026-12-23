package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.SalesOrder;
import com.erp.erp.sales.entity.SalesStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesOrderSummary(
        Long id,
        String number,
        String customerName,
        String warehouseName,
        SalesStatus status,
        LocalDate orderDate,
        LocalDate expectedDate,
        BigDecimal total
) {
    public static SalesOrderSummary from(SalesOrder order) {
        return new SalesOrderSummary(
                order.getId(),
                order.getNumber(),
                order.getCustomer().getName(),
                order.getWarehouse().getName(),
                order.getStatus(),
                order.getOrderDate(),
                order.getExpectedDate(),
                order.getTotal()
        );
    }
}