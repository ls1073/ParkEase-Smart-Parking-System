package com.parkease.service.impl;

import com.parkease.dto.request.UpdateProfileRequest;
import com.parkease.dto.response.UserResponse;
import com.parkease.entity.User;
import com.parkease.exception.UserNotFoundException;
import com.parkease.mapper.UserMapper;
import com.parkease.repository.UserRepository;
import com.parkease.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link UserService} handling profile and admin user management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse getProfile(Long userId) {
        User user = findUserById(userId);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserById(userId);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());

        User updatedUser = userRepository.save(user);
        log.info("Profile updated for user id: {}", userId);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse blockUser(Long userId) {
        User user = findUserById(userId);
        user.setEnabled(false);
        User savedUser = userRepository.save(user);
        log.info("User blocked, id: {}", userId);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse unblockUser(Long userId) {
        User user = findUserById(userId);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);
        log.info("User unblocked, id: {}", userId);
        return userMapper.toResponse(savedUser);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
    }

}
