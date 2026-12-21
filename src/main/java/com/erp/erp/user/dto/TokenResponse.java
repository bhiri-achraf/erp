package com.erp.erp.user.dto;

public record TokenResponse(
        String accessToken, String refreshToken
) {
}
