package com.proiect.camin_backend.service;

import com.proiect.camin_backend.model.RefreshToken;
import com.proiect.camin_backend.repository.RefreshTokenRepository;
import com.proiect.camin_backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    
    private final RefreshTokenRepository refreshTokenRepo;
    private final JwtService jwtService;
    
    @Value("${app.jwt.refresh-ttl-ms}")
    private long refreshTtlMs;
    
    @Transactional
    public String createRefreshToken(String userEmail) {
        // Revoke all existing tokens for this user
        refreshTokenRepo.revokeAllByUserEmail(userEmail);
        
        // Create new token
        String tokenValue = UUID.randomUUID().toString();
        RefreshToken token = RefreshToken.builder()
                .token(tokenValue)
                .userEmail(userEmail)
                .expiresAt(Instant.now().plusMillis(refreshTtlMs))
                .revoked(false)
                .build();
        
        refreshTokenRepo.save(token);
        return tokenValue;
    }
    
    @Transactional
    public boolean isValidToken(String token) {
        return refreshTokenRepo.findByTokenAndRevokedFalse(token)
                .map(rt -> rt.getExpiresAt().isAfter(Instant.now()))
                .orElse(false);
    }
    
    @Transactional
    public String getUserEmailFromToken(String token) {
        return refreshTokenRepo.findByTokenAndRevokedFalse(token)
                .filter(rt -> rt.getExpiresAt().isAfter(Instant.now()))
                .map(RefreshToken::getUserEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired refresh token"));
    }
    
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepo.revokeByToken(token);
    }
    
    @Transactional
    public void revokeAllTokensForUser(String userEmail) {
        refreshTokenRepo.revokeAllByUserEmail(userEmail);
    }
}
