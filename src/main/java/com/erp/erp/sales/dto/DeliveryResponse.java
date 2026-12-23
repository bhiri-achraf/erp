package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.Delivery;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record DeliveryResponse(
        Long id,
        String number,
        Long salesOrderId,
        String orderNumber,
        String customerName,
        String warehouseName,
        LocalDate deliveryDate,
        String notes,
        String createdBy,
        Instant createdAt,
        List<DeliveryLineResponse> lines
) {
    public static DeliveryResponse from(Delivery delivery) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getNumber(),
                delivery.getSalesOrder().getId(),
                delivery.getSalesOrder().getNumber(),
                delivery.getSalesOrder().getCustomer().getName(),
                delivery.getSalesOrder().getWarehouse().getName(),
                delivery.getDeliveryDate(),
                delivery.getNotes(),
                delivery.getCreatedBy().getFullName(),
                delivery.getCreatedAt(),
                delivery.getLines().stream().map(DeliveryLineResponse::from).toList()
        );
    }
}
