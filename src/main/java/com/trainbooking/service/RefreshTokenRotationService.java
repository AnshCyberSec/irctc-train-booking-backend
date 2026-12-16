package com.trainbooking.service;

import com.trainbooking.entity.RefreshToken;
import com.trainbooking.entity.User;
import com.trainbooking.enums.RotationStatus;
import com.trainbooking.repository.RefreshTokenRepository;
import com.trainbooking.repository.UserRepository;
import com.trainbooking.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenRotationService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${jwt.refresh-token-expiry-ms}")
    private long refreshTokenExpiryMs;

    public record RotationResult(RotationStatus status, String accessToken, String plainRefreshToken, Long userId){}

    @Transactional
    public RotationResult rotateToken(String hashedToken){
        RefreshToken existingToken = refreshTokenRepository.findByTokenWithLock(hashedToken).orElse(null);

        if (existingToken == null){
            return new RotationResult(RotationStatus.INVALID_TOKEN,null,null,null);
        }

        User user = existingToken.getUser();

        if (existingToken.isRevoked()){
            return new RotationResult(RotationStatus.REUSE_DETECTED,null,null,user.getId());
        }

        if (existingToken.getExpiresAt().isBefore(Instant.now())){
            return new RotationResult(RotationStatus.EXPIRED_TOKEN,null,null,null);
        }
        if (!user.isEnabled()){
            return new RotationResult(RotationStatus.DISABLED_TOKEN,null,null,null);
        }

        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(),user.getEmail(),user.getRole().name());
        String newPlainRefreshToken = jwtTokenProvider.generateRefreshToken(user.getId(),user.getEmail());

        RefreshToken newRefreshToken = new RefreshToken();
        newRefreshToken.setUser(userRepository.getReferenceById(user.getId()));
        newRefreshToken.setToken(hashToken(newPlainRefreshToken));
        newRefreshToken.setExpiresAt(Instant.now().plusMillis(refreshTokenExpiryMs));
        newRefreshToken.setRevoked(false);
        refreshTokenRepository.save(newRefreshToken);

        return new RotationResult(RotationStatus.SUCCESS,newAccessToken,newPlainRefreshToken,user.getId());
    }

    private String hashToken(String  token){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }catch (NoSuchAlgorithmException e){
            log.error("SHA-256 algorithm not available",e);
            throw new RuntimeException("Internal Server Error");
        }
    }
}
