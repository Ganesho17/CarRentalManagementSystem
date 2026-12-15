package com.carrental.exception;

/**
 * Thrown when a requested entity (car, customer, or booking) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
