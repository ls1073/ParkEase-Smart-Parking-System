package com.parkease.controller;

import com.parkease.dto.response.ApiResponse;
import com.parkease.dto.response.ParkingSlotResponse;
import com.parkease.service.ParkingSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles read-only parking slot endpoints available to authenticated users.
 * Slot creation/modification is restricted to admins via {@link AdminController}.
 */
@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class ParkingSlotController {

    private final ParkingSlotService parkingSlotService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ParkingSlotResponse>>> getAllSlots() {
        List<ParkingSlotResponse> response = parkingSlotService.getAllSlots();
        return ResponseEntity.ok(ApiResponse.success("Slots retrieved successfully", response));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<ParkingSlotResponse>>> getAvailableSlots() {
        List<ParkingSlotResponse> response = parkingSlotService.getAvailableSlots();
        return ResponseEntity.ok(ApiResponse.success("Available slots retrieved successfully", response));
    }

    @GetMapping("/{slotId}")
    public ResponseEntity<ApiResponse<ParkingSlotResponse>> getSlotById(@PathVariable Long slotId) {
        ParkingSlotResponse response = parkingSlotService.getSlotById(slotId);
        return ResponseEntity.ok(ApiResponse.success("Slot retrieved successfully", response));
    }
}
