package com.parkease.dto.response;

import com.parkease.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response payload representing a booking.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {

    private Long id;
    private LocalDateTime bookingTime;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private BigDecimal totalAmount;
    private BookingStatus status;

    private Long userId;
    private String userName;

    private Long vehicleId;
    private String vehicleNumber;

    private Long slotId;
    private String slotNumber;
}
