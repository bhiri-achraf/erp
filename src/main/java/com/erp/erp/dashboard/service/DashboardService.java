package com.erp.erp.dashboard.service;

import com.erp.erp.dashboard.dto.MoneyOverview;
import com.erp.erp.dashboard.dto.WorkOverview;
import com.erp.erp.dashboard.repository.LowStockRepository;
import com.erp.erp.purchase.dto.SupplierBillSummary;
import com.erp.erp.purchase.repository.SupplierBillRepository;
import com.erp.erp.sales.dto.CustomerInvoiceSummary;
import com.erp.erp.sales.dto.SalesOrderSummary;
import com.erp.erp.sales.entity.SalesStatus;
import com.erp.erp.sales.repository.CreditNoteRepository;
import com.erp.erp.sales.repository.CustomerInvoiceRepository;
import com.erp.erp.sales.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Only reads: what needs attention today
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {
    private static final Limit ROWS = Limit.of(5);
    private static final int DAYS_AHEAD = 7;
    private static final List<SalesStatus> TO_DELIVER =
            List.of(SalesStatus.CONFIRMED, SalesStatus.PARTIALLY_DELIVERED);

    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final SupplierBillRepository supplierBillRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final LowStockRepository lowStockRepository;

    public MoneyOverview money() {
        LocalDate today = LocalDate.now();
        LocalDate thisMonth = today.withDayOfMonth(1);
        LocalDate payUntil = today.plusDays(DAYS_AHEAD);
        return new MoneyOverview(
                sales(thisMonth),
                sales(thisMonth.minusMonths(1)),
                customerInvoiceRepository.sumLate(today),
                customerInvoiceRepository.findLate(today, ROWS).stream()
                        .map(CustomerInvoiceSummary::from).toList(),
                supplierBillRepository.sumToPay(payUntil),
                supplierBillRepository.findToPay(payUntil, ROWS).stream()
                        .map(SupplierBillSummary::from).toList()
        );
    }

    public WorkOverview work() {
        return new WorkOverview(
                salesOrderRepository.countByStatusIn(TO_DELIVER),
                salesOrderRepository.findNext(TO_DELIVER, ROWS).stream()
                        .map(SalesOrderSummary::from).toList(),
                lowStockRepository.countLow(),
                lowStockRepository.findLowest(ROWS)
        );
    }

    // what we invoiced in this month, minus what we took back
    private BigDecimal sales(LocalDate firstDay) {
        LocalDate nextMonth = firstDay.plusMonths(1);
        return customerInvoiceRepository.sumSubtotal(firstDay, nextMonth)
                .subtract(creditNoteRepository.sumSubtotal(firstDay, nextMonth));
    }
}
