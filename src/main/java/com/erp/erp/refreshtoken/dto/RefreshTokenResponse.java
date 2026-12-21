package com.erp.erp.refreshtoken.dto;

import com.erp.erp.refreshtoken.RefreshToken;

import java.time.Instant;

public record RefreshTokenResponse(
        Long id,
        String userAgent,
        String ip,
        Instant createdAt,
        Instant lastUsedAt
) {
    public static RefreshTokenResponse from(RefreshToken refreshToken) {
        return new RefreshTokenResponse(
                refreshToken.getId(),
                refreshToken.getUserAgent(),
                refreshToken.getIp(),
                refreshToken.getCreatedAt(),
                refreshToken.getUpdatedAt()
        );
    }
}
