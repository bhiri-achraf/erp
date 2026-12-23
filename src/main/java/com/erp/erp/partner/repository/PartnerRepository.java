package com.erp.erp.partner.repository;

import com.erp.erp.partner.entity.Partner;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface PartnerRepository extends JpaRepository<Partner, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
    boolean existsByTaxId(String taxId);
    boolean existsByTaxIdAndIdNot(String taxId, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Partner> findLockedById(Long id);
}
