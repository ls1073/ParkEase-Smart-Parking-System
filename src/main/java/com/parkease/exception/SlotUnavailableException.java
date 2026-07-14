package com.parkease.exception;

/**
 * Thrown when attempting to book a parking slot that is not available.
 */
public class SlotUnavailableException extends RuntimeException {

    public SlotUnavailableException(String message) {
        super(message);
    }
}
