package com.parkease.service.impl;

import com.parkease.dto.request.BookingRequest;
import com.parkease.dto.response.BookingResponse;
import com.parkease.entity.*;
import com.parkease.exception.*;
import com.parkease.mapper.BookingMapper;
import com.parkease.repository.BookingRepository;
import com.parkease.repository.ParkingSlotRepository;
import com.parkease.repository.UserRepository;
import com.parkease.repository.VehicleRepository;
import com.parkease.service.BookingService;
import com.parkease.util.ParkingFeeCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link BookingService} handling the full booking
 * lifecycle: slot reservation, vehicle entry/exit, fee calculation and
 * slot status transitions.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingFeeCalculator parkingFeeCalculator;
    private final BookingMapper bookingMapper;

    @Override
    @Transactional
    public BookingResponse bookSlot(Long userId, BookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Vehicle vehicle = vehicleRepository.findByIdAndUserId(request.getVehicleId(), userId)
                .orElseThrow(() -> new VehicleNotFoundException(
                        "Vehicle not found with id: " + request.getVehicleId() + " for this user"));

        ParkingSlot slot = parkingSlotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new ParkingSlotNotFoundException(
                        "Parking slot not found with id: " + request.getSlotId()));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new SlotUnavailableException(
                    "Parking slot " + slot.getSlotNumber() + " is not available for booking");
        }

        // Reserve the slot
        slot.setStatus(SlotStatus.BOOKED);
        parkingSlotRepository.save(slot);

        Booking booking = Booking.builder()
                .user(user)
                .vehicle(vehicle)
                .parkingSlot(slot)
                .status(BookingStatus.ACTIVE)
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Slot {} booked by user id: {}, booking id: {}", slot.getSlotNumber(), userId, savedBooking.getId());
        return bookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new SlotUnavailableException("Only active bookings can be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        ParkingSlot slot = booking.getParkingSlot();
        slot.setStatus(SlotStatus.AVAILABLE);
        parkingSlotRepository.save(slot);

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking cancelled, id: {} by user id: {}", bookingId, userId);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    @Transactional
    public BookingResponse recordVehicleEntry(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new SlotUnavailableException("Vehicle entry can only be recorded for active bookings");
        }

        ParkingSlot slot = booking.getParkingSlot();
        if (slot.getStatus() != SlotStatus.BOOKED) {
            throw new SlotUnavailableException("Slot must be in BOOKED status to record vehicle entry");
        }

        booking.setEntryTime(LocalDateTime.now());
        slot.setStatus(SlotStatus.OCCUPIED);
        parkingSlotRepository.save(slot);

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Vehicle entry recorded for booking id: {}", bookingId);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    @Transactional
    public BookingResponse recordVehicleExit(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new SlotUnavailableException("Vehicle exit can only be recorded for active bookings");
        }

        if (booking.getEntryTime() == null) {
            throw new SlotUnavailableException("Vehicle entry must be recorded before exit");
        }

        LocalDateTime exitTime = LocalDateTime.now();
        booking.setExitTime(exitTime);

        var fee = parkingFeeCalculator.calculateFee(
                booking.getVehicle().getVehicleType(), booking.getEntryTime(), exitTime);
        booking.setTotalAmount(fee);
        booking.setStatus(BookingStatus.COMPLETED);

        // Slot becomes available after payment/completion
        ParkingSlot slot = booking.getParkingSlot();
        slot.setStatus(SlotStatus.AVAILABLE);
        parkingSlotRepository.save(slot);

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Vehicle exit recorded for booking id: {}, fee: {}", bookingId, fee);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    public List<BookingResponse> getBookingHistory(Long userId) {
        return bookingRepository.findByUserIdOrderByBookingTimeDesc(userId).stream()
                .map(bookingMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(bookingMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + bookingId));
        return bookingMapper.toResponse(booking);
    }

}
