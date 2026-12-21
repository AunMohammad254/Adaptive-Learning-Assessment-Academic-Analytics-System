package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseRepository implements Repository<Course, Long> {
    private final DatabaseManager db;

    public CourseRepository(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public Course save(Course course) {
        if (course.getId() == null) {
            String sql = "INSERT INTO courses (code, title, description, teacher_id, archived) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, course.getCode());
                ps.setString(2, course.getTitle());
                ps.setString(3, course.getDescription());
                ps.setLong(4, course.getTeacherId());
                ps.setInt(5, course.isArchived() ? 1 : 0);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        course.setId(keys.getLong(1));
                    }
                }
                return course;
            } catch (SQLException e) {
                throw new DatabaseException("Failed to create course '" + course.getCode() + "': " + e.getMessage(), e);
            }
        } else {
            String sql = "UPDATE courses SET code = ?, title = ?, description = ?, teacher_id = ?, archived = ? WHERE id = ?";
            try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, course.getCode());
                ps.setString(2, course.getTitle());
                ps.setString(3, course.getDescription());
                ps.setLong(4, course.getTeacherId());
                ps.setInt(5, course.isArchived() ? 1 : 0);
                ps.setLong(6, course.getId());
                ps.executeUpdate();
                return course;
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update course #" + course.getId() + ": " + e.getMessage(), e);
            }
        }
    }

    @Override
    public Optional<Course> findById(Long id) {
        String sql = """
                SELECT c.id, c.code, c.title, c.description, c.teacher_id, c.archived, u.full_name AS teacher_name
                FROM courses c
                JOIN users u ON u.id = c.teacher_id
                WHERE c.id = ?
                """;
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load course #" + id + ": " + e.getMessage(), e);
        }
    }

    public Optional<Course> findByCode(String code) {
        String sql = """
                SELECT c.id, c.code, c.title, c.description, c.teacher_id, c.archived, u.full_name AS teacher_name
                FROM courses c
                JOIN users u ON u.id = c.teacher_id
                WHERE LOWER(c.code) = LOWER(?)
                """;
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find course by code '" + code + "': " + e.getMessage(), e);
        }
    }

    @Override
    public List<Course> findAll() {
        String sql = """
                SELECT c.id, c.code, c.title, c.description, c.teacher_id, c.archived, u.full_name AS teacher_name
                FROM courses c
                JOIN users u ON u.id = c.teacher_id
                ORDER BY c.archived, c.code
                """;
        return queryList(sql, ps -> {});
    }

    public List<Course> findByTeacherId(Long teacherId) {
        String sql = """
                SELECT c.id, c.code, c.title, c.description, c.teacher_id, c.archived, u.full_name AS teacher_name
                FROM courses c
                JOIN users u ON u.id = c.teacher_id
                WHERE c.teacher_id = ?
                ORDER BY c.archived, c.code
                """;
        return queryList(sql, ps -> ps.setLong(1, teacherId));
    }

    public List<Course> findActiveEnrolledByStudentId(Long studentId) {
        String sql = """
                SELECT c.id, c.code, c.title, c.description, c.teacher_id, c.archived, u.full_name AS teacher_name
                FROM courses c
                JOIN enrollments e ON e.course_id = c.id
                JOIN users u ON u.id = c.teacher_id
                WHERE e.student_id = ? AND c.archived = 0
                ORDER BY c.code
                """;
        return queryList(sql, ps -> ps.setLong(1, studentId));
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete course #" + id + ": " + e.getMessage(), e);
        }
    }

    private List<Course> queryList(String sql, StatementBinder binder) {
        List<Course> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query courses: " + e.getMessage(), e);
        }
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course(
                rs.getLong("id"),
                rs.getString("code"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getLong("teacher_id"),
                rs.getInt("archived") == 1
        );
        c.setTeacherName(rs.getString("teacher_name"));
        return c;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }
}
