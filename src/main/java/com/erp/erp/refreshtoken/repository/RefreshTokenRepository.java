package com.erp.erp.refreshtoken.repository;

import com.erp.erp.refreshtoken.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from RefreshToken s where s.tokenHash =:hash")
    Optional<RefreshToken> findAndLockByHash(String hash);
    List<RefreshToken> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByIdDesc(Long userId, Instant now);

    Optional<RefreshToken> findByIdAndUserId(Long id, Long userId);

}
