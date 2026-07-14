package com.parkease.service;

import com.parkease.dto.request.UpdateProfileRequest;
import com.parkease.dto.response.UserResponse;

import java.util.List;

/**
 * Handles user profile management and admin-level user operations.
 */
public interface UserService {

    UserResponse getProfile(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    List<UserResponse> getAllUsers();

    UserResponse blockUser(Long userId);

    UserResponse unblockUser(Long userId);
}
