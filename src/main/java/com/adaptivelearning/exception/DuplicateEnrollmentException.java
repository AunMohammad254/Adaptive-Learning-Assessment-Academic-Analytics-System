package com.adaptivelearning.exception;

public class DuplicateEnrollmentException extends BusinessRuleException {
    public DuplicateEnrollmentException(String message) {
        super("BR-10", message);
    }
}
