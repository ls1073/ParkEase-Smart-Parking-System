package com.parkease.exception;

/**
 * Thrown when attempting to create a parking slot with a slot number that already exists.
 */
public class SlotAlreadyExistsException extends RuntimeException {

    public SlotAlreadyExistsException(String message) {
        super(message);
    }
}
