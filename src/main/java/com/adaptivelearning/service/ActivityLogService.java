package com.adaptivelearning.service;

import com.adaptivelearning.model.ActivityLog;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.ActivityLogRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Records and retrieves audit/activity log entries (FR-20).
 */
public class ActivityLogService {
    private final ActivityLogRepository logRepository;

    public ActivityLogService(ActivityLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public ActivityLog record(User actor, String action, String details) {
        Long userId = actor != null ? actor.getId() : null;
        String username = actor != null ? actor.getUsername() : "system";
        return logRepository.save(new ActivityLog(null, userId, username, action, details, LocalDateTime.now()));
    }

    public List<ActivityLog> getRecentLogs(User actor, int limit) {
        RoleGuard.requireRole(actor, Role.ADMIN, Role.TEACHER);
        return logRepository.findRecent(Math.max(1, limit));
    }
}
