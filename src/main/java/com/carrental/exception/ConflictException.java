package com.carrental.exception;

/**
 * Thrown when an operation conflicts with existing state (e.g., duplicate ID or overlapping booking).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
