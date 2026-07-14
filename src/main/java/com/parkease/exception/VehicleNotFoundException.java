package com.parkease.exception;

/**
 * Thrown when a requested vehicle cannot be found.
 */
public class VehicleNotFoundException extends RuntimeException {

    public VehicleNotFoundException(String message) {
        super(message);
    }
}
