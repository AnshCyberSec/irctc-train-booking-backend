package com.trainbooking.service.impl;

import com.trainbooking.dto.request.LoginRequest;
import com.trainbooking.dto.request.RefreshTokenRequest;
import com.trainbooking.dto.request.RegisterRequest;
import com.trainbooking.dto.response.AuthResponse;
import com.trainbooking.dto.response.UserProfileResponse;
import com.trainbooking.entity.RefreshToken;
import com.trainbooking.entity.User;
import com.trainbooking.enums.Role;
import com.trainbooking.enums.RotationStatus;
import com.trainbooking.exception.DuplicateResourceException;
import com.trainbooking.exception.InvalidTokenException;
import com.trainbooking.mapper.UserMapper;
import com.trainbooking.repository.RefreshTokenRepository;
import com.trainbooking.repository.UserRepository;
import com.trainbooking.security.CustomUserDetails;
import com.trainbooking.security.JwtTokenProvider;
import com.trainbooking.service.AuthService;
import com.trainbooking.service.RedisTokenService;
import com.trainbooking.service.RefreshTokenRotationService;
import com.trainbooking.service.TokenRevocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenRevocationService tokenRevocationService;
    private final RefreshTokenRotationService rotationService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final RedisTokenService redisTokenService;
    @Value("${jwt.refresh-token-expiry-ms}")
    private long refreshTokenExpiryMs;

    @Override
    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)){
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(Role.USER);
        user.setEnabled(true);

        try {
            userRepository.saveAndFlush(user);
        }catch (DataIntegrityViolationException e){
            log.warn("Race condition caught for email: {}",normalizedEmail);
            throw new DuplicateResourceException("Email already in use");
        }
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail,request.getPassword()));

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String accessToken = jwtTokenProvider.generateAccessToken(userDetails.getId(),userDetails.getUsername(),userDetails.getRole().name());

        String plainRefreshToken = jwtTokenProvider.generateRefreshToken(userDetails.getId(),userDetails.getUsername());

        saveRefreshToken(userDetails.getId(),plainRefreshToken);

        String jti = jwtTokenProvider.extractJti(accessToken);
        redisTokenService.addActiveJti(userDetails.getId(),jti);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(plainRefreshToken)
                .tokenType("Bearer")
                .accessTokenExpiresInMs(jwtTokenProvider.getAccessTokenExpiryMs())
                .build();
    }

    private void saveRefreshToken(Long userId,String plainToken){
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(userRepository.getReferenceById(userId));
        refreshToken.setToken(hashToken(plainToken));
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshTokenExpiryMs));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
    }

    private String hashToken(String token){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }catch (NoSuchAlgorithmException e){
            log.error("SH-256 algorithm not available",e);
            throw new RuntimeException("Internal Server Error");
        }
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String hashedToken = hashToken(request.getRefreshToken());

        RefreshTokenRotationService.RotationResult result = rotationService.rotateToken(hashedToken);

        if (result.status() == RotationStatus.REUSE_DETECTED){
            tokenRevocationService.revokeAllTokensSafely(result.userId());
            throw new InvalidTokenException("Security alert: Refresh token reuse detected. All sessions revoked");
        }

        if (result.status() != RotationStatus.SUCCESS){
            throw new InvalidTokenException("Invalid or expired refresh token. Status: " + result.status());
        }

        String newJti = jwtTokenProvider.extractJti(result.accessToken());
        redisTokenService.addActiveJti(result.userId(),newJti);

        return AuthResponse.builder()
                .accessToken(result.accessToken())
                .refreshToken(result.plainRefreshToken())
                .tokenType("Bearer")
                .accessTokenExpiresInMs(jwtTokenProvider.getAccessTokenExpiryMs())
                .build();
    }


    @Override
    @Transactional
    public void logout(String refreshToken) {
        String hashedToken = hashToken(refreshToken);

        RefreshToken token = refreshTokenRepository.findByToken(hashedToken)
                .orElseThrow(() -> new InvalidTokenException(
                        "Invalid refresh token"
                ));

        User user = token.getUser();

        tokenRevocationService.revokeAllOnLogout(user.getId());
        redisTokenService.blacklistAllActiveJtis(user.getId());

        log.info("Global logout successful for user: {}",token.getUser().getEmail());
    }

    @Override
    public UserProfileResponse getCurrentUserProfile() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return UserProfileResponse.builder()
                .id(userDetails.getId())
                .email(userDetails.getEmail())
                .fullName(userDetails.getFullName())
                .phone(userDetails.getPhone())
                .role(userDetails.getRole())
                .build();

    }
}
