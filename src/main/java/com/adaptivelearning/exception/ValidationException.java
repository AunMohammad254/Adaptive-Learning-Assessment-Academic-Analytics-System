package com.adaptivelearning.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown when input validation fails; carries field-level messages for UI inline errors (FR-06).
 */
public class ValidationException extends AppException {
    private final Map<String, String> fieldErrors;

    public ValidationException(String message) {
        super(message);
        this.fieldErrors = Collections.emptyMap();
    }

    public ValidationException(String field, String fieldMessage) {
        super(fieldMessage);
        Map<String, String> map = new LinkedHashMap<>();
        map.put(field, fieldMessage);
        this.fieldErrors = Collections.unmodifiableMap(map);
    }

    public ValidationException(Map<String, String> fieldErrors) {
        super(fieldErrors.isEmpty() ? "Validation failed." : fieldErrors.values().iterator().next());
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
