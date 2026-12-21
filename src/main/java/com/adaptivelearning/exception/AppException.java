package com.adaptivelearning.exception;

/**
 * Base exception for all application-specific errors with clear user-facing messages (NFR-02).
 */
public class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
