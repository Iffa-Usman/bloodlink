package com.bloodlink.exception;

/** Thrown when a row does not exist, or the current user is not allowed to see it. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
