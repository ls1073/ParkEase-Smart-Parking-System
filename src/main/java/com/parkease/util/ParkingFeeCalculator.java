package com.parkease.util;

import com.parkease.entity.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Calculates parking fees based on vehicle type and duration parked.
 * Charges are applied on an hourly basis, with any partial hour rounded up
 * to the next full hour. A minimum of one hour is always charged.
 */
@Component
public class ParkingFeeCalculator {

    private static final Map<VehicleType, BigDecimal> HOURLY_RATES = Map.of(
            VehicleType.BIKE, BigDecimal.valueOf(20),
            VehicleType.CAR, BigDecimal.valueOf(50),
            VehicleType.SUV, BigDecimal.valueOf(70),
            VehicleType.EV, BigDecimal.valueOf(40)
    );

    /**
     * Calculates the total parking fee.
     *
     * @param vehicleType the type of the parked vehicle
     * @param entryTime   the time the vehicle entered the parking slot
     * @param exitTime    the time the vehicle exited the parking slot
     * @return the total fee, rounded to two decimal places
     */
    public BigDecimal calculateFee(VehicleType vehicleType, LocalDateTime entryTime, LocalDateTime exitTime) {
        if (entryTime == null || exitTime == null) {
            throw new IllegalArgumentException("Entry time and exit time must not be null");
        }
        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Exit time cannot be before entry time");
        }

        long minutesParked = Duration.between(entryTime, exitTime).toMinutes();
        long hoursParked = (long) Math.ceil(minutesParked / 60.0);
        if (hoursParked < 1) {
            hoursParked = 1;
        }

        BigDecimal rate = HOURLY_RATES.getOrDefault(vehicleType, BigDecimal.valueOf(50));
        return rate.multiply(BigDecimal.valueOf(hoursParked)).setScale(2, RoundingMode.HALF_UP);
    }
}
