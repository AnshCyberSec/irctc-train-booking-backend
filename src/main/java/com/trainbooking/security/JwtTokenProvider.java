package com.trainbooking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessTokenExpiryMs;
    private final long refreshTokenExpiryMs;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiry-ms}") long accessTokenExpiryMs,
            @Value("${jwt.refresh-token-expiry-ms}") long refreshTokenExpiryMs) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiryMs = accessTokenExpiryMs;
        this.refreshTokenExpiryMs = refreshTokenExpiryMs;
    }

    public String generateAccessToken(Long userId, String email, String role) {
        return generateToken(userId, email, Map.of("role", role), accessTokenExpiryMs);
    }

    public String generateRefreshToken(Long userId, String email) {
        return generateToken(userId, email, Map.of(), refreshTokenExpiryMs);
    }

    public Claims parseAndValidate(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isValid(String token) {
        try {
            parseAndValidate(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Invalid JWT: {}", ex.getMessage());
            return false;
        }
    }

    public String extractEmail(String token) {
        return parseAndValidate(token).getSubject();
    }

    public Long extractUserId(String token) {
        return parseAndValidate(token).get("userId", Long.class);
    }

    public String extractJti(String token){
        return parseAndValidate(token).getId();
    }

    public long getAccessTokenExpiryMs() {
        return accessTokenExpiryMs;
    }

    private String generateToken(Long userId, String email, Map<String, Object> extraClaims, long expiryMs) {
        Date now = new Date();
        return Jwts.builder()
                .claims(extraClaims)
                .claim("userId", userId)
                .subject(email)
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiryMs))
                .signWith(secretKey)
                .compact();
    }
}