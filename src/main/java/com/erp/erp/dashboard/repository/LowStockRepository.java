package com.erp.erp.dashboard.repository;

import com.erp.erp.dashboard.dto.LowStock;
import com.erp.erp.product.entity.Product;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface LowStockRepository extends Repository<Product, Long> {

    // left join: a product that was never in stock has no stock level, and it's the most urgent one.
    // reorderLevel 0 = nobody asked to watch this product
    @Query("""
            select new com.erp.erp.dashboard.dto.LowStock(p.id, p.sku, p.name,
                coalesce(sum(l.quantityOnHand - l.quantityReserved), 0), p.reorderLevel)
            from Product p
            left join StockLevel l on l.product = p
            where p.type = GOODS and p.active = true and p.reorderLevel > 0
            group by p.id, p.sku, p.name, p.reorderLevel
            having coalesce(sum(l.quantityOnHand - l.quantityReserved), 0) <= p.reorderLevel
            order by coalesce(sum(l.quantityOnHand - l.quantityReserved), 0) / p.reorderLevel, p.name
            """)
    List<LowStock> findLowest(Limit limit);

    @Query("""
            select count(p) from Product p
            where p.type = GOODS and p.active = true and p.reorderLevel > 0
              and coalesce((select sum(l.quantityOnHand - l.quantityReserved)
                            from StockLevel l where l.product = p), 0) <= p.reorderLevel
            """)
    long countLow();
}
