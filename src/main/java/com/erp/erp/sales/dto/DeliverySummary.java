package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.Delivery;

import java.time.LocalDate;

public record DeliverySummary(
        Long id,
        String number,
        Long salesOrderId,
        String orderNumber,
        String customerName,
        String warehouseName,
        LocalDate deliveryDate,
        String createdBy
) {
    public static DeliverySummary from(Delivery delivery) {
        return new DeliverySummary(
                delivery.getId(),
                delivery.getNumber(),
                delivery.getSalesOrder().getId(),
                delivery.getSalesOrder().getNumber(),
                delivery.getSalesOrder().getCustomer().getName(),
                delivery.getSalesOrder().getWarehouse().getName(),
                delivery.getDeliveryDate(),
                delivery.getCreatedBy().getFullName()
        );
    }
}
