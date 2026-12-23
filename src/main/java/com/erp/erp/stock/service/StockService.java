package com.erp.erp.stock.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.product.entity.Product;
import com.erp.erp.product.entity.ProductType;
import com.erp.erp.product.repository.ProductRepository;
import com.erp.erp.purchase.entity.GoodsReceiptLine;
import com.erp.erp.purchase.entity.PurchaseOrderLine;
import com.erp.erp.sales.entity.CustomerReturnLine;
import com.erp.erp.sales.entity.DeliveryLine;
import com.erp.erp.sales.entity.SalesOrderLine;
import com.erp.erp.stock.dto.MovementStockResponse;
import com.erp.erp.stock.dto.StockAdjustmentRequest;
import com.erp.erp.stock.dto.StockLevelResponse;
import com.erp.erp.stock.entity.StockLevel;
import com.erp.erp.stock.entity.StockMovement;
import com.erp.erp.stock.entity.StockType;
import com.erp.erp.stock.repository.StockLevelRepository;
import com.erp.erp.stock.repository.StockMovementRepository;
import com.erp.erp.user.entity.User;
import com.erp.erp.user.repository.UserRepository;
import com.erp.erp.warehouse.entity.Warehouse;
import com.erp.erp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockService {
    private static final Map<String, String> LEVEL_SORTABLE = Map.of(
            "productName", "product.name",
            "warehouseName", "warehouse.name",
            "quantityOnHand", "quantityOnHand"
    );
    private static final Map<String, String> MOVEMENT_SORTABLE = Map.of(
            "createdAt", "createdAt",
            "productName", "product.name"
    );

    private final StockLevelRepository stockLevelRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;

    public PageResponse<StockLevelResponse> findLevels(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, LEVEL_SORTABLE, Sort.by("product.name"));
        return PageResponse.from(stockLevelRepository.findAll(pageable).map(StockLevelResponse::from));
    }

    public PageResponse<MovementStockResponse> findMovements(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, MOVEMENT_SORTABLE, Sort.by("createdAt").descending());
        return PageResponse.from(stockMovementRepository.findAll(pageable).map(MovementStockResponse::from));
    }

    @Transactional
    public StockLevelResponse adjust(StockAdjustmentRequest request, Long userId) {
        Product product = productRepository.findLockedById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found"));
        Warehouse warehouse = warehouseRepository.findById(request.warehouseId())
                .orElseThrow(() -> new NotFoundException("Warehouse not found"));
        checkQuantity(product, request.quantity());

        StockLevel level = stockLevelRepository
                .findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                .orElseGet(() -> newLevel(product, warehouse));

        BigDecimal newQuantity = level.getQuantityOnHand().add(request.quantity());
        if (newQuantity.compareTo(level.getQuantityReserved()) < 0) {
            throw new ConflictException("Not enough stock. Available: "
                    + level.getAvailable().stripTrailingZeros().toPlainString());
        }

        stockMovementRepository.save(new StockMovement(product, warehouse, StockType.ADJUSTMENT,
                request.quantity(), product.getAverageCost(), request.note().trim(),
                userRepository.getReferenceById(userId)));
        level.setQuantityOnHand(newQuantity);
        return StockLevelResponse.from(stockLevelRepository.saveAndFlush(level));
    }

    private void checkQuantity(Product product, BigDecimal quantity) {
        if (product.getType() == ProductType.SERVICE) {
            throw new ConflictException("A service has no stock");
        }
        if (quantity.signum() == 0) {
            throw new ConflictException("The quantity can't be 0");
        }
        checkUnit(product, quantity);
    }

    private void checkUnit(Product product, BigDecimal quantity) {
        if (!product.getUom().isAllowsDecimal() && quantity.stripTrailingZeros().scale() > 0) {
            throw new ConflictException("This unit doesn't allow decimals");
        }
    }
    private StockLevel newLevel(Product product, Warehouse warehouse) {
        StockLevel level = new StockLevel();
        level.setProduct(product);
        level.setWarehouse(warehouse);
        return level;
    }

    // called by a goods receipt, inside its transaction
    @Transactional(propagation = Propagation.MANDATORY)
    public void receive(GoodsReceiptLine receiptLine, User user) {
        PurchaseOrderLine orderLine = receiptLine.getPurchaseOrderLine();
        BigDecimal arrived = receiptLine.getQuantity();
        // locked: two receipts of the same product must not calculate the average together
        Product product = productRepository.findLockedById(orderLine.getProduct().getId())
                .orElseThrow(() -> new NotFoundException("Product not found"));
        checkUnit(product, arrived);
        if (product.getType() == ProductType.SERVICE) {
            return; // received, but nothing to put on a shelf
        }
        // before the stock changes: the average needs the old quantity
        product.updateAverageCost(stockLevelRepository.totalOnHand(product.getId()), arrived, orderLine.getUnitPrice());

        Warehouse warehouse = orderLine.getPurchaseOrder().getWarehouse();
        StockLevel level = stockLevelRepository
                .findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                .orElseGet(() -> newLevel(product, warehouse));
        level.setQuantityOnHand(level.getQuantityOnHand().add(arrived));
        stockLevelRepository.save(level);
        stockMovementRepository.save(new StockMovement(receiptLine, user));
    }

    // a confirmed sales order: the goods stay on the shelf, but they are promised
    @Transactional(propagation = Propagation.MANDATORY)
    public void reserve(Long productId, Long warehouseId, BigDecimal quantity) {
        // locked: two orders must not promise the same last laptop
        Product product = productRepository.findLockedById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        if (product.getType() == ProductType.SERVICE) {
            return; // nothing on a shelf
        }
        StockLevel level = stockLevelRepository.findByProductIdAndWarehouseId(productId, warehouseId).orElse(null);
        BigDecimal available = level == null ? BigDecimal.ZERO : level.getAvailable();
        if (available.compareTo(quantity) < 0) {
            throw new ConflictException(product.getName() + ": only "
                    + available.stripTrailingZeros().toPlainString() + " available");
        }
        level.setQuantityReserved(level.getQuantityReserved().add(quantity));
    }

    // a cancelled sales order: other customers can buy the goods again
    @Transactional(propagation = Propagation.MANDATORY)
    public void release(Long productId, Long warehouseId, BigDecimal quantity) {
        productRepository.findLockedById(productId);
        stockLevelRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                .ifPresent(level -> level.setQuantityReserved(level.getQuantityReserved().subtract(quantity)));
    }

    // called by a delivery, inside its transaction
    @Transactional(propagation = Propagation.MANDATORY)
    public void deliver(DeliveryLine deliveryLine, User user) {
        SalesOrderLine orderLine = deliveryLine.getSalesOrderLine();
        BigDecimal leaving = deliveryLine.getQuantity();
        Product product = productRepository.findLockedById(orderLine.getProduct().getId())
                .orElseThrow(() -> new NotFoundException("Product not found"));
        checkUnit(product, leaving);
        if (product.getType() == ProductType.SERVICE) {
            return; // done for the customer, but nothing leaves a shelf
        }
        StockLevel level = stockLevelRepository
                .findByProductIdAndWarehouseId(product.getId(), orderLine.getSalesOrder().getWarehouse().getId())
                .orElseThrow(() -> new ConflictException(product.getName() + " has no stock in this warehouse"));
        // both go down: the goods left, and the promise is kept
        level.setQuantityOnHand(level.getQuantityOnHand().subtract(leaving));
        level.setQuantityReserved(level.getQuantityReserved().subtract(leaving));
        stockMovementRepository.save(new StockMovement(deliveryLine, user));
    }

    // called by a customer return, inside its transaction
    @Transactional(propagation = Propagation.MANDATORY)
    public void takeBack(CustomerReturnLine returnLine, User user) {
        DeliveryLine deliveryLine = returnLine.getDeliveryLine();
        SalesOrderLine orderLine = deliveryLine.getSalesOrderLine();
        BigDecimal back = returnLine.getQuantity();
        Product product = productRepository.findLockedById(orderLine.getProduct().getId())
                .orElseThrow(() -> new NotFoundException("Product not found"));
        if (product.getType() == ProductType.SERVICE) {
            throw new ConflictException(product.getName() + " is a service: it can't come back");
        }
        checkUnit(product, back);
        StockMovement left = stockMovementRepository.findByDeliveryLineId(deliveryLine.getId())
                .orElseThrow(() -> new NotFoundException("Stock movement not found"));
        // before the stock changes: the average needs the old quantity
        product.updateAverageCost(stockLevelRepository.totalOnHand(product.getId()), back, left.getUnitCost());

        StockLevel level = stockLevelRepository
                .findByProductIdAndWarehouseId(product.getId(), orderLine.getSalesOrder().getWarehouse().getId())
                .orElseThrow(() -> new NotFoundException("Stock level not found"));
        level.setQuantityOnHand(level.getQuantityOnHand().add(back)); // not reserved: anyone can buy it
        stockMovementRepository.save(new StockMovement(returnLine, left.getUnitCost(), user));
    }
}
