package com.parkease.controller;

import com.parkease.dto.request.VehicleRequest;
import com.parkease.dto.response.ApiResponse;
import com.parkease.dto.response.VehicleResponse;
import com.parkease.security.UserPrincipal;
import com.parkease.service.VehicleService;
import com.parkease.util.AppConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles vehicle management endpoints scoped to the authenticated user.
 */
@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> addVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody VehicleRequest request) {
        VehicleResponse response = vehicleService.addVehicle(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.SUCCESS_VEHICLE_ADDED, response));
    }

    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long vehicleId) {
        vehicleService.deleteVehicle(principal.getId(), vehicleId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_VEHICLE_DELETED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getMyVehicles(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<VehicleResponse> response = vehicleService.getVehiclesByUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved successfully", response));
    }

    @GetMapping("/{vehicleId}")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long vehicleId) {
        VehicleResponse response = vehicleService.getVehicleById(principal.getId(), vehicleId);
        return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", response));
    }
}
