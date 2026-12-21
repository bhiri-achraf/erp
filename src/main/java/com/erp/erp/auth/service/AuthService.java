package com.erp.erp.auth.service;

import com.erp.erp.common.exception.UnauthorizedException;
import com.erp.erp.refreshtoken.dto.RefreshTokenResponse;
import com.erp.erp.refreshtoken.service.RefreshTokenService;
import com.erp.erp.user.dto.*;
import com.erp.erp.user.entity.User;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final String fakeHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.fakeHash = passwordEncoder.encode("nobody has this password");
    }

    @Transactional
    public TokenResponse login(LoginRequest request, String userAgent, String ip) {
        User user = userRepository.findByEmail(request.email().toLowerCase(Locale.ROOT)).orElse(null);

        // unknown email: check a fake hash, so the answer takes the same time
        String hash = user == null || user.getPasswordHash() == null ? fakeHash : user.getPasswordHash();
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);

        if (user == null || user.getPasswordHash() == null || !passwordOk || !user.isActive()) {
            throw new UnauthorizedException("Wrong email or password");
        }
        user.setLastLoginAt(Instant.now());
        String refreshToken = refreshTokenService.open(user, userAgent, ip);
        return new TokenResponse(jwtService.createAccessToken(user), refreshToken);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        RefreshTokenService.Renewed renewed = refreshTokenService.renew(request.refreshToken());
        return new TokenResponse(jwtService.createAccessToken(renewed.user()), renewed.refreshToken());
    }

    @Transactional
    public void logout(RefreshRequest request) {
        refreshTokenService.close(request.refreshToken());
    }

}
