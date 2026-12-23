package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerReturn;
import com.erp.erp.sales.entity.Delivery;
import com.erp.erp.sales.entity.SalesOrder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CustomerReturnResponse(
        Long id,
        String number,
        Long deliveryId,
        String deliveryNumber,
        Long salesOrderId,
        String orderNumber,
        String customerName,
        String warehouseName,
        LocalDate returnDate,
        String reason,
        String createdBy,
        Instant createdAt,
        List<CustomerReturnLineResponse> lines
) {
    public static CustomerReturnResponse from(CustomerReturn customerReturn) {
        Delivery delivery = customerReturn.getDelivery();
        SalesOrder order = delivery.getSalesOrder();
        return new CustomerReturnResponse(
                customerReturn.getId(),
                customerReturn.getNumber(),
                delivery.getId(),
                delivery.getNumber(),
                order.getId(),
                order.getNumber(),
                order.getCustomer().getName(),
                order.getWarehouse().getName(),
                customerReturn.getReturnDate(),
                customerReturn.getReason(),
                customerReturn.getCreatedBy().getFullName(),
                customerReturn.getCreatedAt(),
                customerReturn.getLines().stream().map(CustomerReturnLineResponse::from).toList()
        );
    }
}
