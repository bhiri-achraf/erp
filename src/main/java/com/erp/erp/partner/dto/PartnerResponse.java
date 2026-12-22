package com.erp.erp.partner.dto;

import com.erp.erp.partner.entity.Partner;

import java.math.BigDecimal;
import java.time.Instant;

public record PartnerResponse(
        Long id,
        String code,
        String name,
        boolean customer,
        boolean supplier,
        String taxId,

        String email,
        String phone,
        String address,
        String city,
        String country,
        int paymentTermsDays,
        BigDecimal creditLimit,
        boolean active,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
    public static PartnerResponse from(Partner partner) {
        return new PartnerResponse(
                partner.getId(),
                partner.getCode(),
                partner.getName(),
                partner.isCustomer(),
                partner.isSupplier(),
                partner.getTaxId(),
                partner.getEmail(),
                partner.getPhone(),
                partner.getAddress(),
                partner.getCity(),
                partner.getCountry(),
                partner.getPaymentTermsDays(),
                partner.getCreditLimit(),
                partner.isActive(),
                partner.getNotes(),
                partner.getCreatedAt(),
                partner.getUpdatedAt()
        );
    }
}
