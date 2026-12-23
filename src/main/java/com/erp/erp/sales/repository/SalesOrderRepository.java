package com.erp.erp.sales.repository;


import com.erp.erp.sales.entity.SalesStatus;
import com.erp.erp.sales.entity.SalesOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Collection;
import java.util.Optional;

public interface SalesOrderRepository
        extends JpaRepository<SalesOrder, Long>, JpaSpecificationExecutor<SalesOrder> {
    @Override
    @EntityGraph(attributePaths = {"customer", "warehouse"})
    Page<SalesOrder> findAll(Specification<SalesOrder> filters, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "createdBy", "lines", "lines.product"})
    Optional<SalesOrder> findWithLinesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SalesOrder> findLockedById(Long id);

    long countByStatusIn(Collection<SalesStatus> statuses);

    // no expected date = at the end
    @EntityGraph(attributePaths = {"customer", "warehouse"})
    @Query("""
            select o from SalesOrder o
            where o.status in :statuses
            order by o.expectedDate nulls last, o.id
            """)
    List<SalesOrder> findNext(Collection<SalesStatus> statuses, Limit limit);
}
