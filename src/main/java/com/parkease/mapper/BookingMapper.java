package com.parkease.mapper;

import com.parkease.dto.response.BookingResponse;
import com.parkease.entity.Booking;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .bookingTime(booking.getBookingTime())
                .entryTime(booking.getEntryTime())
                .exitTime(booking.getExitTime())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .userId(booking.getUser().getId())
                .userName(booking.getUser().getFirstName() + " " + booking.getUser().getLastName())
                .vehicleId(booking.getVehicle().getId())
                .vehicleNumber(booking.getVehicle().getVehicleNumber())
                .slotId(booking.getParkingSlot().getId())
                .slotNumber(booking.getParkingSlot().getSlotNumber())
                .build();
    }
}
