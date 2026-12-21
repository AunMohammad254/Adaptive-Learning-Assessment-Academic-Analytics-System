package com.adaptivelearning.service;

import com.adaptivelearning.model.ActivityLog;
import com.adaptivelearning.model.Exportable;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.ActivityLogRepository;
import com.adaptivelearning.util.CsvExporter;
import com.adaptivelearning.util.ValidationUtil;

import java.nio.file.Path;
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

    public void exportLogsToCsv(User actor, int limit, Path targetFile) {
        List<ActivityLog> logs = getRecentLogs(actor, limit);
        Exportable exportable = new Exportable() {
            @Override
            public String[] getCsvHeaders() {
                return new String[]{"Timestamp", "Username", "Action", "Details"};
            }

            @Override
            public List<String[]> toCsvRows() {
                return logs.stream().map(l -> new String[]{
                        ValidationUtil.formatDateTime(l.getCreatedAt()),
                        l.getUsername() != null ? l.getUsername() : "",
                        l.getAction() != null ? l.getAction() : "",
                        l.getDetails() != null ? l.getDetails() : ""
                }).toList();
            }
        };
        CsvExporter.exportToFile(exportable, targetFile);
    }
}
