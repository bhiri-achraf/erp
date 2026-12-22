package com.erp.erp.purchase.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.partner.repository.PartnerRepository;
import com.erp.erp.product.entity.Product;
import com.erp.erp.product.repository.ProductRepository;
import com.erp.erp.purchase.dto.*;
import com.erp.erp.purchase.entity.PurchaseOrder;
import com.erp.erp.purchase.repository.PurchaseOrderRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import com.erp.erp.warehouse.entity.Warehouse;
import com.erp.erp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.erp.erp.common.text.Texts.textOrNull;

import java.math.BigDecimal;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PurchaseOrderService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "supplierName", "supplier.name",
            "orderDate", "orderDate",
            "status", "status",
            "total", "total"
    );
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final PartnerRepository partnerRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public PageResponse<PurchaseOrderSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(purchaseOrderRepository.findAll(pageable).map(PurchaseOrderSummary::from));
    }

    public PurchaseOrderResponse findOne(Long id) {
        return purchaseOrderRepository.findWithLinesById(id)
                .map(PurchaseOrderResponse::from)
                .orElseThrow(() -> new NotFoundException("Purchase order not found"));
    }

    @Transactional
    public PurchaseOrderResponse create(PurchaseOrderRequest request, Long userId) {
        PurchaseOrder order = new PurchaseOrder();
        apply(order, request);
        order.setCreatedBy(userRepository.getReferenceById(userId));
        // last: the number stays locked until the end of the transaction
        order.setNumber(numberSequenceService.next("PURCHASE_ORDER"));
        return PurchaseOrderResponse.from(purchaseOrderRepository.save(order));
    }

    @Transactional
    public PurchaseOrderResponse update(Long id, UpdatePurchaseOrder request) {
        PurchaseOrder order = lock(id);
        if (order.getLockVersion() != request.lockVersion()) {
            throw new ConflictException("Someone else changed this order. Reload it and try again");
        }
        order.clearLines();
        // delete the old lines now, or the new line 1 meets the old line 1
        purchaseOrderRepository.flush();
        apply(order, request.order());
        return PurchaseOrderResponse.from(purchaseOrderRepository.saveAndFlush(order));
    }

    @Transactional
    public PurchaseOrderResponse confirm(Long id) {
        PurchaseOrder order = lock(id);
        order.confirm();
        return PurchaseOrderResponse.from(purchaseOrderRepository.saveAndFlush(order));
    }

    @Transactional
    public PurchaseOrderResponse cancel(Long id) {
        PurchaseOrder order = lock(id);
        order.cancel();
        return PurchaseOrderResponse.from(purchaseOrderRepository.saveAndFlush(order));
    }

    private PurchaseOrder lock(Long id) {
        return purchaseOrderRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Purchase order not found"));
    }

    private void apply(PurchaseOrder order, PurchaseOrderRequest request) {
        order.setSupplier(findSupplier(request.supplierId()));
        order.setWarehouse(findWarehouse(request.warehouseId()));
        order.setOrderDate(request.orderDate());
        order.setExpectedDate(request.expectedDate());
        order.setNotes(textOrNull(request.notes()));

        for (PurchaseOrderLineRequest line : request.lines()) {
            Product product = findProduct(line.productId());
            checkUnit(product, line.quantity());
            BigDecimal price = line.unitPrice() != null ? line.unitPrice() : product.getPurchasePrice();
            order.addLine(product, line.quantity(), price);
        }
    }

    private Partner findSupplier(Long id) {
        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier not found"));
        if (!partner.isSupplier() || !partner.isActive()) {
            throw new ConflictException(partner.getName() + " is not an active supplier");
        }
        return partner;
    }

    private Warehouse findWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warehouse not found"));
        if (!warehouse.isActive()) {
            throw new ConflictException(warehouse.getName() + " is not active");
        }
        return warehouse;
    }

    private Product findProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        if (!product.isActive()) {
            throw new ConflictException(product.getName() + " is not active");
        }
        return product;
    }

    private void checkUnit(Product product, BigDecimal quantity) {
        if (!product.getUom().isAllowsDecimal() && quantity.stripTrailingZeros().scale() > 0) {
            throw new ConflictException(product.getName() + ": this unit doesn't allow decimals");
        }
    }

}
