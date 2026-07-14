package com.parkease.service;

import com.parkease.dto.request.BookingRequest;
import com.parkease.dto.response.BookingResponse;

import java.util.List;

/**
 * Handles the full booking lifecycle: creation, vehicle entry/exit, fee
 * calculation, cancellation, and history retrieval.
 */
public interface BookingService {

    BookingResponse bookSlot(Long userId, BookingRequest request);

    BookingResponse cancelBooking(Long userId, Long bookingId);

    BookingResponse recordVehicleEntry(Long bookingId);

    BookingResponse recordVehicleExit(Long bookingId);

    List<BookingResponse> getBookingHistory(Long userId);

    List<BookingResponse> getAllBookings();

    BookingResponse getBookingById(Long bookingId);
}
