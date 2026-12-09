package com.trainbooking.service;

import com.trainbooking.dto.request.LoginRequest;
import com.trainbooking.dto.request.RefreshTokenRequest;
import com.trainbooking.dto.request.RegisterRequest;
import com.trainbooking.dto.response.AuthResponse;
import com.trainbooking.dto.response.UserProfileResponse;


public interface AuthService {
    UserProfileResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String refreshToken);

    UserProfileResponse getCurrentUserProfile();
}
