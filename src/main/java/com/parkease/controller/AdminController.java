package com.parkease.controller;

import com.parkease.dto.request.ParkingSlotRequest;
import com.parkease.dto.response.ApiResponse;
import com.parkease.dto.response.BookingResponse;
import com.parkease.dto.response.ParkingSlotResponse;
import com.parkease.dto.response.UserResponse;
import com.parkease.service.BookingService;
import com.parkease.service.ParkingSlotService;
import com.parkease.service.UserService;
import com.parkease.util.AppConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles admin-only endpoints for managing slots, users and bookings.
 * All endpoints under /api/admin require ROLE_ADMIN, enforced in {@code SecurityConfig}.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ParkingSlotService parkingSlotService;
    private final UserService userService;
    private final BookingService bookingService;

    // ---- Slot management ----

    @PostMapping("/slots")
    public ResponseEntity<ApiResponse<ParkingSlotResponse>> createSlot(@Valid @RequestBody ParkingSlotRequest request) {
        ParkingSlotResponse response = parkingSlotService.createSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.SUCCESS_SLOT_CREATED, response));
    }

    @PutMapping("/slots/{slotId}")
    public ResponseEntity<ApiResponse<ParkingSlotResponse>> updateSlot(
            @PathVariable Long slotId, @Valid @RequestBody ParkingSlotRequest request) {
        ParkingSlotResponse response = parkingSlotService.updateSlot(slotId, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_SLOT_UPDATED, response));
    }

    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<ApiResponse<Void>> deleteSlot(@PathVariable Long slotId) {
        parkingSlotService.deleteSlot(slotId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_SLOT_DELETED));
    }

    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<ParkingSlotResponse>>> getAllSlots() {
        List<ParkingSlotResponse> response = parkingSlotService.getAllSlots();
        return ResponseEntity.ok(ApiResponse.success("Slots retrieved successfully", response));
    }

    // ---- User management ----

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> response = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", response));
    }

    @PutMapping("/users/{userId}/block")
    public ResponseEntity<ApiResponse<UserResponse>> blockUser(@PathVariable Long userId) {
        UserResponse response = userService.blockUser(userId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_USER_BLOCKED, response));
    }

    @PutMapping("/users/{userId}/unblock")
    public ResponseEntity<ApiResponse<UserResponse>> unblockUser(@PathVariable Long userId) {
        UserResponse response = userService.unblockUser(userId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_USER_UNBLOCKED, response));
    }

    // ---- Booking oversight ----

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings() {
        List<BookingResponse> response = bookingService.getAllBookings();
        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully", response));
    }
}
