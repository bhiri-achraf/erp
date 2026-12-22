package com.erp.erp.stock.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.product.entity.Product;
import com.erp.erp.product.entity.ProductType;
import com.erp.erp.product.repository.ProductRepository;
import com.erp.erp.stock.dto.MovementStockResponse;
import com.erp.erp.stock.dto.StockAdjustmentRequest;
import com.erp.erp.stock.dto.StockLevelResponse;
import com.erp.erp.stock.entity.StockLevel;
import com.erp.erp.stock.entity.StockMovement;
import com.erp.erp.stock.entity.StockType;
import com.erp.erp.stock.repository.StockLevelRepository;
import com.erp.erp.stock.repository.StockMovementRepository;
import com.erp.erp.user.repository.UserRepository;
import com.erp.erp.warehouse.entity.Warehouse;
import com.erp.erp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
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
        Product product = productRepository.findById(request.productId())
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
}
