package com.parkease.service;

import com.parkease.dto.request.LoginRequest;
import com.parkease.dto.request.RegisterRequest;
import com.parkease.dto.response.AuthResponse;

/**
 * Handles authentication-related operations: registration, login, token refresh and logout.
 */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String refreshToken);

    void logout(String email);
}
