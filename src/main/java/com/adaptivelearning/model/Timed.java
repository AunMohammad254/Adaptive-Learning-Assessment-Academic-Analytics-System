package com.adaptivelearning.model;

import java.time.LocalDateTime;

/**
 * Contract for time-bounded assessments (FR-08, FR-10, FR-11).
 */
public interface Timed {
    int getTimeLimitMinutes();
    LocalDateTime getOpenAt();
    LocalDateTime getCloseAt();
    boolean isOpenAt(LocalDateTime moment);
}
