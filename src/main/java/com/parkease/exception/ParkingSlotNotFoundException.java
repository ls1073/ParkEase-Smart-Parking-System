package com.parkease.exception;

/**
 * Thrown when a requested parking slot cannot be found.
 */
public class ParkingSlotNotFoundException extends RuntimeException {

    public ParkingSlotNotFoundException(String message) {
        super(message);
    }
}
