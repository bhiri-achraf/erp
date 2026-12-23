package com.erp.erp.sales.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.Filters;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.partner.repository.PartnerRepository;
import com.erp.erp.product.entity.Product;
import com.erp.erp.product.repository.ProductRepository;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.entity.SalesOrder;
import com.erp.erp.sales.entity.SalesOrderLine;
import com.erp.erp.sales.entity.SalesStatus;
import com.erp.erp.sales.repository.SalesOrderRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.stock.service.StockService;
import com.erp.erp.user.repository.UserRepository;
import com.erp.erp.warehouse.entity.Warehouse;
import com.erp.erp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.erp.erp.common.text.Texts.textOrNull;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SalesOrderService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "customerName", "customer.name",
            "orderDate", "orderDate",
            "status", "status",
            "total", "total"
    );
    private final SalesOrderRepository salesOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final PartnerRepository partnerRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final StockService stockService;
    private final CustomerCreditService customerCreditService;

    public PageResponse<SalesOrderSummary> findAll(int page, int size, String sort,
                                                   String search, SalesStatus status) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        Specification<SalesOrder> filters = Specification.allOf(
                Filters.contains(search, "number", "customer.name"),
                Filters.equal("status", status));
        return PageResponse.from(salesOrderRepository.findAll(filters, pageable).map(SalesOrderSummary::from));
    }

    public SalesOrderResponse findOne(Long id) {
        return salesOrderRepository.findWithLinesById(id)
                .map(SalesOrderResponse::from)
                .orElseThrow(() -> new NotFoundException("Sales order not found"));
    }

    @Transactional
    public SalesOrderResponse create(SalesOrderRequest request, Long userId) {
        SalesOrder order = new SalesOrder();
        apply(order, request);
        order.setCreatedBy(userRepository.getReferenceById(userId));
        // last: the number stays locked until the end of the transaction
        order.setNumber(numberSequenceService.next("SALES_ORDER"));
        return SalesOrderResponse.from(salesOrderRepository.save(order));
    }

    @Transactional
    public SalesOrderResponse update(Long id, UpdateSalesOrder request) {
        SalesOrder order = lock(id);
        if (order.getLockVersion() != request.lockVersion()) {
            throw new ConflictException("Someone else changed this order. Reload it and try again");
        }
        order.clearLines();
        // delete the old lines now, or the new line 1 meets the old line 1
        salesOrderRepository.flush();
        apply(order, request.order());
        return SalesOrderResponse.from(salesOrderRepository.saveAndFlush(order));
    }

    @Transactional
    public SalesOrderResponse confirm(Long id) {
        SalesOrder order = lock(id);
        order.confirm();
        customerCreditService.check(order);
        for (SalesOrderLine line : byProduct(order)) {
            stockService.reserve(line.getProduct().getId(), order.getWarehouse().getId(), line.getQuantity());
        }
        return SalesOrderResponse.from(salesOrderRepository.saveAndFlush(order));
    }

    @Transactional
    public SalesOrderResponse cancel(Long id) {
        SalesOrder order = lock(id);
        boolean reserved = order.getStatus() == SalesStatus.CONFIRMED; // a draft has reserved nothing
        order.cancel();
        if (reserved) {
            for (SalesOrderLine line : byProduct(order)) {
                stockService.release(line.getProduct().getId(), order.getWarehouse().getId(), line.getQuantity());
            }
        }
        return SalesOrderResponse.from(salesOrderRepository.saveAndFlush(order));
    }

    // always lock the products in the same order, or two orders can wait for each other forever
    private List<SalesOrderLine> byProduct(SalesOrder order) {
        return order.getLines().stream()
                .sorted(Comparator.comparing((SalesOrderLine line) -> line.getProduct().getId()))
                .toList();
    }

    private SalesOrder lock(Long id) {
        return salesOrderRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Sales order not found"));
    }

    private void apply(SalesOrder order, SalesOrderRequest request) {
        order.setCustomer(findCustomer(request.customerId()));
        order.setWarehouse(findWarehouse(request.warehouseId()));
        order.setOrderDate(request.orderDate());
        order.setExpectedDate(request.expectedDate());
        order.setNotes(textOrNull(request.notes()));

        for (SalesOrderLineRequest line : request.lines()) {
            Product product = findProduct(line.productId());
            checkUnit(product, line.quantity());
            BigDecimal price = line.unitPrice() != null ? line.unitPrice() : product.getSalePrice();
            BigDecimal discount = line.discountRate() != null ? line.discountRate() : BigDecimal.ZERO;
            order.addLine(product, line.quantity(), price, discount);
        }
    }

    private Partner findCustomer(Long id) {
        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        if (!partner.isCustomer() || !partner.isActive()) {
            throw new ConflictException(partner.getName() + " is not an active customer");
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
