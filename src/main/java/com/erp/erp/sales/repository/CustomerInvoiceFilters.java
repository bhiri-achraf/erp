package com.erp.erp.sales.repository;

import com.erp.erp.sales.dto.InvoiceFilter;
import com.erp.erp.sales.entity.CustomerInvoice;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class CustomerInvoiceFilters {
    private CustomerInvoiceFilters() {}

    // the same rules as getRemaining() and isOverdue() in CustomerInvoice
    public static Specification<CustomerInvoice> is(InvoiceFilter filter, LocalDate today) {
        if (filter == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Expression<BigDecimal> remaining = remaining(root, cb);
            return switch (filter) {
                case OPEN -> cb.greaterThan(remaining, BigDecimal.ZERO);
                case LATE -> cb.and(
                        cb.greaterThan(remaining, BigDecimal.ZERO),
                        cb.lessThan(root.get("dueDate"), today));
                case SETTLED -> cb.equal(remaining, BigDecimal.ZERO);
                case TO_REFUND -> cb.lessThan(remaining, BigDecimal.ZERO);
            };
        };
    }

    // total - paid - credited + refunded
    private static Expression<BigDecimal> remaining(Root<CustomerInvoice> root, CriteriaBuilder cb) {
        Expression<BigDecimal> notPaid = cb.diff(root.<BigDecimal>get("total"), root.<BigDecimal>get("amountPaid"));
        Expression<BigDecimal> notCredited = cb.diff(notPaid, root.<BigDecimal>get("amountCredited"));
        return cb.sum(notCredited, root.<BigDecimal>get("amountRefunded"));
    }
}
