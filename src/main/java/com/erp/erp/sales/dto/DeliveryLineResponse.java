package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.DeliveryLine;
import com.erp.erp.sales.entity.SalesOrderLine;

import java.math.BigDecimal;

public record DeliveryLineResponse(
        Long id,
        Long productId,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal returnedQty
) {
    public static DeliveryLineResponse from(DeliveryLine line) {
        SalesOrderLine orderLine = line.getSalesOrderLine();
        return new DeliveryLineResponse(
                line.getId(),
                orderLine.getProduct().getId(),
                orderLine.getProduct().getSku(),
                orderLine.getDescription(),
                line.getQuantity(),
                line.getReturnedQty()
        );
    }
}
