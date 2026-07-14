package com.parkease.exception;

/**
 * Thrown when attempting to register a vehicle number that already exists.
 */
public class VehicleAlreadyExistsException extends RuntimeException {

    public VehicleAlreadyExistsException(String message) {
        super(message);
    }
}
