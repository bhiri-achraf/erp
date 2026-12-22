package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.GoodsReceiptLine;
import com.erp.erp.purchase.entity.PurchaseOrderLine;

import java.math.BigDecimal;

public record GoodsReceiptLineResponse(
        Long id,
        Long productId,
        String sku,
        String description,
        BigDecimal quantity
) {
    public static GoodsReceiptLineResponse from(GoodsReceiptLine line) {
        PurchaseOrderLine orderLine = line.getPurchaseOrderLine();
        return new GoodsReceiptLineResponse(
                line.getId(),
                orderLine.getProduct().getId(),
                orderLine.getProduct().getSku(),
                orderLine.getDescription(),
                line.getQuantity()
        );
    }
}
