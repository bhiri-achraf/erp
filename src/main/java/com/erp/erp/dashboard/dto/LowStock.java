package com.erp.erp.dashboard.dto;

import java.math.BigDecimal;

// available = in all the warehouses, without what is reserved for orders
public record LowStock(Long productId, String sku, String name, BigDecimal available, BigDecimal reorderLevel) {
}
