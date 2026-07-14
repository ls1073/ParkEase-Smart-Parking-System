package com.parkease.exception;

/**
 * Thrown when a requested booking cannot be found.
 */
public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(String message) {
        super(message);
    }
}
