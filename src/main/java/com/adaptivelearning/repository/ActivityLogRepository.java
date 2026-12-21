package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.ActivityLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ActivityLogRepository implements Repository<ActivityLog, Long> {
    private final DatabaseManager db;

    public ActivityLogRepository(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public ActivityLog save(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (user_id, username, action, details, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (log.getUserId() != null) {
                ps.setLong(1, log.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, log.getUsername());
            ps.setString(3, log.getAction());
            ps.setString(4, log.getDetails());
            ps.setString(5, (log.getCreatedAt() != null ? log.getCreatedAt() : LocalDateTime.now()).toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    log.setId(keys.getLong(1));
                }
            }
            return log;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to write activity log: " + e.getMessage(), e);
        }
    }

    public List<ActivityLog> findRecent(int limit) {
        String sql = "SELECT * FROM activity_logs ORDER BY id DESC LIMIT ?";
        List<ActivityLog> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load activity logs: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ActivityLog> findById(Long id) {
        String sql = "SELECT * FROM activity_logs WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load activity log #" + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<ActivityLog> findAll() {
        return findRecent(200);
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM activity_logs WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete activity log #" + id + ": " + e.getMessage(), e);
        }
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        long uid = rs.getLong("user_id");
        Long userId = rs.wasNull() ? null : uid;
        return new ActivityLog(
                rs.getLong("id"),
                userId,
                rs.getString("username"),
                rs.getString("action"),
                rs.getString("details"),
                LocalDateTime.parse(rs.getString("created_at"))
        );
    }
}
