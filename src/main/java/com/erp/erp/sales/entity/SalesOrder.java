package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.product.entity.Product;
import com.erp.erp.user.entity.User;
import com.erp.erp.warehouse.entity.Warehouse;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_order")
@Getter
@NoArgsConstructor
public class SalesOrder extends BaseUpdatedEntity {

    @Setter
    @Column(nullable = false,unique = true)
    private String number;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "customer_id")
    private Partner customer;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalesStatus status = SalesStatus.DRAFT;

    @Setter
    @Column(nullable = false)
    private LocalDate orderDate;

    @Setter
    private LocalDate  expectedDate;

    @Column(nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Setter
    private String notes;


    private Instant confirmedAt;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Version
    @Column(nullable = false)
    private int lockVersion;

    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNo")
    private List<SalesOrderLine> lines = new ArrayList<>();

    public void addLine(Product product, BigDecimal quantity, BigDecimal unitPrice, BigDecimal discountRate) {
        SalesOrderLine line = new SalesOrderLine(this, lines.size() + 1, product, quantity, unitPrice, discountRate);
        lines.add(line);
        subtotal = subtotal.add(line.getLineSubtotal());
        taxTotal = taxTotal.add(line.getLineTax());
        total = subtotal.add(taxTotal);
    }

    public void clearLines() {
        requireDraft("edited");
        lines.clear();
        subtotal = BigDecimal.ZERO;
        taxTotal = BigDecimal.ZERO;
        total = BigDecimal.ZERO;
    }

    public void confirm() {
        requireDraft("confirmed");
        status = SalesStatus.CONFIRMED;
        confirmedAt = Instant.now();
    }

    public void cancel() {
        if (status != SalesStatus.DRAFT && status != SalesStatus.CONFIRMED) {
            throw new ConflictException("This order can't be cancelled: it is " + status);
        }
        status = SalesStatus.CANCELLED;
    }

    private void requireDraft(String action) {
        if (status != SalesStatus.DRAFT) {
            throw new ConflictException("Only a draft can be " + action + ": this order is " + status);
        }
    }
}
