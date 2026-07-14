package com.parkease.service;

import com.parkease.dto.request.VehicleRequest;
import com.parkease.dto.response.VehicleResponse;

import java.util.List;

/**
 * Handles CRUD operations for vehicles owned by users.
 */
public interface VehicleService {

    VehicleResponse addVehicle(Long userId, VehicleRequest request);

    void deleteVehicle(Long userId, Long vehicleId);

    List<VehicleResponse> getVehiclesByUser(Long userId);

    VehicleResponse getVehicleById(Long userId, Long vehicleId);
}
