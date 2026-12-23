package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerReturn;
import com.erp.erp.sales.entity.Delivery;

import java.time.LocalDate;

public record CustomerReturnSummary(
        Long id,
        String number,
        Long deliveryId,
        String deliveryNumber,
        String customerName,
        String warehouseName,
        LocalDate returnDate,
        String reason
) {
    public static CustomerReturnSummary from(CustomerReturn customerReturn) {
        Delivery delivery = customerReturn.getDelivery();
        return new CustomerReturnSummary(
                customerReturn.getId(),
                customerReturn.getNumber(),
                delivery.getId(),
                delivery.getNumber(),
                delivery.getSalesOrder().getCustomer().getName(),
                delivery.getSalesOrder().getWarehouse().getName(),
                customerReturn.getReturnDate(),
                customerReturn.getReason()
        );
    }
}
