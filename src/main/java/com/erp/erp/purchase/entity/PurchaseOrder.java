package com.erp.erp.purchase.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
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
@Table(name = "purchase_order")
@Getter
@NoArgsConstructor
public class PurchaseOrder extends BaseUpdatedEntity {

    @Setter
    @Column(nullable = false,unique = true)
    private String number;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "supplier_id")
    private Partner supplier;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status = PurchaseStatus.DRAFT;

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

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNo")
    private List<PurchaseOrderLine> lines = new ArrayList<>();

    public void addLine(Product product, BigDecimal quantity, BigDecimal unitPrice) {
        PurchaseOrderLine line = new PurchaseOrderLine(this, lines.size() + 1, product, quantity, unitPrice);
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
        status = PurchaseStatus.CONFIRMED;
        confirmedAt = Instant.now();
    }

    public void cancel() {
        if (status != PurchaseStatus.DRAFT && status != PurchaseStatus.CONFIRMED) {
            throw new ConflictException("This order can't be cancelled: it is " + status);
        }
        status = PurchaseStatus.CANCELLED;
    }

    private void requireDraft(String action) {
        if (status != PurchaseStatus.DRAFT) {
            throw new ConflictException("Only a draft can be " + action + ": this order is " + status);
        }
    }

    PurchaseOrderLine receive(Long lineId, BigDecimal arrived) {
        if (status != PurchaseStatus.CONFIRMED && status != PurchaseStatus.PARTIALLY_RECEIVED) {
            throw new ConflictException("Only a confirmed order can be received: this order is " + status);
        }
        PurchaseOrderLine line = findLine(lineId);
        line.receive(arrived);

        boolean complete = lines.stream().allMatch(l -> l.getRemainingQty().signum() == 0);
        status = complete ? PurchaseStatus.RECEIVED : PurchaseStatus.PARTIALLY_RECEIVED;
        return line;
    }

    PurchaseOrderLine bill(Long lineId, BigDecimal billed) {
        PurchaseOrderLine line = findLine(lineId);
        line.bill(billed);
        return line;
    }

    private PurchaseOrderLine findLine(Long lineId) {
        return lines.stream()
                .filter(l -> l.getId().equals(lineId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("This line is not in the order"));
    }
}
