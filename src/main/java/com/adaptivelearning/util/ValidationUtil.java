package com.adaptivelearning.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class ValidationUtil {
    public static final DateTimeFormatter DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ValidationUtil() {}

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    public static String formatDateTime(LocalDateTime dt) {
        return dt == null ? "" : dt.format(DISPLAY_DATE_TIME);
    }

    public static LocalDateTime parseDateTime(String raw) {
        if (isBlank(raw)) return null;
        String trimmed = raw.trim();
        try {
            return LocalDateTime.parse(trimmed, DISPLAY_DATE_TIME);
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(trimmed);
        }
    }
}
