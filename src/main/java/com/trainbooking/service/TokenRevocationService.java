package com.trainbooking.service;

import com.trainbooking.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenRevocationService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeAllTokensSafely(Long userId) {
        log.warn("Security Alert: Revoking all refresh tokens for user ID: {}", userId);
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeAllOnLogout(Long userId) {
        log.info("Global logout: Revoking all refresh tokens for user ID: {}", userId);
        refreshTokenRepository.revokeAllByUserId(userId);
    }
}