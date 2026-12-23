package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerReturnLine;
import com.erp.erp.sales.entity.SalesOrderLine;

import java.math.BigDecimal;

public record CustomerReturnLineResponse(
        Long id,
        Long productId,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal toCreditQty
) {
    public static CustomerReturnLineResponse from(CustomerReturnLine line) {
        SalesOrderLine orderLine = line.getDeliveryLine().getSalesOrderLine();
        return new CustomerReturnLineResponse(
                line.getId(),
                orderLine.getProduct().getId(),
                orderLine.getProduct().getSku(),
                orderLine.getDescription(),
                line.getQuantity(),
                line.getToCreditQty()
        );
    }
}
