package com.erp.erp.sales.repository;

import com.erp.erp.partner.entity.Partner;
import com.erp.erp.sales.dto.CustomerCredit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface CustomerCreditRepository extends Repository<Partner, Long> {

    // one query, so an invoice created at the same moment is never missed or counted twice
    @Query("""
            select new com.erp.erp.sales.dto.CustomerCredit(
                c.creditLimit,
                coalesce((select sum(i.total - i.amountPaid - i.amountCredited + i.amountRefunded)
                          from CustomerInvoice i
                          where i.salesOrder.customer = c
                            and i.amountPaid + i.amountCredited - i.amountRefunded < i.total), 0),
                coalesce((select sum(l.lineTotal * (l.quantity - l.invoicedQty - l.neverInvoiceQty) / l.quantity)
                          from SalesOrderLine l
                          where l.salesOrder.customer = c
                            and l.salesOrder.status in (CONFIRMED, PARTIALLY_DELIVERED, DELIVERED)), 0))
            from Partner c
            where c.id = :customerId and c.customer = true
            """)
    Optional<CustomerCredit> findCredit(Long customerId);
}
