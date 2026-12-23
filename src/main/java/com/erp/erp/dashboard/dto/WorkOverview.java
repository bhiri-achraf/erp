package com.erp.erp.dashboard.dto;

import com.erp.erp.sales.dto.SalesOrderSummary;

import java.util.List;

public record WorkOverview(
        long ordersToDeliver,
        List<SalesOrderSummary> nextOrders,
        long lowStockProducts,
        List<LowStock> lowestStock
) {
}
