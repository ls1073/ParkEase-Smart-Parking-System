package com.parkease.controller;

import com.parkease.dto.request.BookingRequest;
import com.parkease.dto.response.ApiResponse;
import com.parkease.dto.response.BookingResponse;
import com.parkease.security.UserPrincipal;
import com.parkease.service.BookingService;
import com.parkease.util.AppConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles booking endpoints for the authenticated user: booking a slot,
 * cancelling, recording vehicle entry/exit, and viewing booking history.
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> bookSlot(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.bookSlot(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.SUCCESS_BOOKING_CREATED, response));
    }

    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long bookingId) {
        BookingResponse response = bookingService.cancelBooking(principal.getId(), bookingId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_BOOKING_CANCELLED, response));
    }

    @PutMapping("/{bookingId}/entry")
    public ResponseEntity<ApiResponse<BookingResponse>> recordVehicleEntry(@PathVariable Long bookingId) {
        BookingResponse response = bookingService.recordVehicleEntry(bookingId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_VEHICLE_ENTRY, response));
    }

    @PutMapping("/{bookingId}/exit")
    public ResponseEntity<ApiResponse<BookingResponse>> recordVehicleExit(@PathVariable Long bookingId) {
        BookingResponse response = bookingService.recordVehicleExit(bookingId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SUCCESS_VEHICLE_EXIT, response));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getBookingHistory(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<BookingResponse> response = bookingService.getBookingHistory(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Booking history retrieved successfully", response));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(@PathVariable Long bookingId) {
        BookingResponse response = bookingService.getBookingById(bookingId);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", response));
    }
}
