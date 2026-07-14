package com.parkease.exception;

/**
 * Thrown when a provided JWT token is invalid or expired.
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
