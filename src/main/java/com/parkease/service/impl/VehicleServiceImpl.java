package com.parkease.service.impl;

import com.parkease.dto.request.VehicleRequest;
import com.parkease.dto.response.VehicleResponse;
import com.parkease.entity.User;
import com.parkease.entity.Vehicle;
import com.parkease.exception.UnauthorizedException;
import com.parkease.exception.UserNotFoundException;
import com.parkease.exception.VehicleAlreadyExistsException;
import com.parkease.exception.VehicleNotFoundException;
import com.parkease.repository.UserRepository;
import com.parkease.repository.VehicleRepository;
import com.parkease.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link VehicleService} handling vehicle CRUD operations,
 * scoped to the owning user.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public VehicleResponse addVehicle(Long userId, VehicleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        if (vehicleRepository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new VehicleAlreadyExistsException(
                    "A vehicle with number " + request.getVehicleNumber() + " already exists");
        }

        Vehicle vehicle = Vehicle.builder()
                .vehicleNumber(request.getVehicleNumber())
                .vehicleType(request.getVehicleType())
                .brand(request.getBrand())
                .model(request.getModel())
                .color(request.getColor())
                .user(user)
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle added: {} for user id: {}", savedVehicle.getVehicleNumber(), userId);
        return mapToVehicleResponse(savedVehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to delete this vehicle");
        }

        vehicleRepository.delete(vehicle);
        log.info("Vehicle deleted, id: {} for user id: {}", vehicleId, userId);
    }

    @Override
    public List<VehicleResponse> getVehiclesByUser(Long userId) {
        return vehicleRepository.findByUserId(userId).stream()
                .map(this::mapToVehicleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponse getVehicleById(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with id: " + vehicleId));
        return mapToVehicleResponse(vehicle);
    }

    private VehicleResponse mapToVehicleResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleType(vehicle.getVehicleType())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .color(vehicle.getColor())
                .ownerId(vehicle.getUser().getId())
                .build();
    }
}
