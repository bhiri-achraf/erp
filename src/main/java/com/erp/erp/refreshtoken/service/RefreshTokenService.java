package com.erp.erp.refreshtoken.service;

import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.exception.UnauthorizedException;
import com.erp.erp.refreshtoken.RefreshToken;
import com.erp.erp.refreshtoken.dto.RefreshTokenResponse;
import com.erp.erp.refreshtoken.repository.RefreshTokenRepository;
import com.erp.erp.user.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RefreshTokenService {
    public record Renewed(User user, String refreshToken) {}

    private final RefreshTokenRepository refreshTokenRepository;

    private final Duration lifeTime;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${app.refresh-token-days}") long days) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.lifeTime = Duration.ofDays(days);
    }

    @Transactional
    public String open(User user,String userAgent,String ip){
        String token = newToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash((hash(token)));
        refreshToken.setUserAgent(shorten(userAgent));
        refreshToken.setIp(ip);
        refreshToken.setExpiresAt(Instant.now().plus(lifeTime));
        refreshTokenRepository.save(refreshToken);
        return token;
    }
    // refresh: the old token stops working, a new one replaces it
    @Transactional
    public Renewed renew(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findAndLockByHash(hash(token))
                .filter(s -> s.getRevokedAt() == null)
                .filter(s -> s.getExpiresAt().isAfter(Instant.now()))
                .filter(s -> s.getUser().isActive())
                .orElseThrow(() -> new UnauthorizedException("Please log in again"));
        String newToken = newToken();
        refreshToken.setTokenHash(hash(newToken));
        refreshToken.setExpiresAt(Instant.now().plus(lifeTime));
        return new Renewed(refreshToken.getUser(), newToken);
    }

    // logout
    @Transactional
    public void close(String token) {
        refreshTokenRepository.findAndLockByHash(hash(token)).ifPresent(this::revoke);
    }

    // "my devices"
    public List<RefreshTokenResponse> findActive(Long userId) {
        return refreshTokenRepository
                .findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByIdDesc(userId, Instant.now())
                .stream().map(RefreshTokenResponse::from).toList();
    }

    @Transactional
    public void closeOne(Long userId, Long id) {
        revoke(refreshTokenRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Session not found: " + id)));
    }

    private void revoke(RefreshToken session) {
        if (session.getRevokedAt() == null) {
            session.setRevokedAt(Instant.now());
        }
    }



    private String newToken(){
        byte[] bytes =  new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
    private String shorten(String userAgent) {
        return userAgent == null || userAgent.length() <= 500 ? userAgent : userAgent.substring(0, 500);
    }



}
