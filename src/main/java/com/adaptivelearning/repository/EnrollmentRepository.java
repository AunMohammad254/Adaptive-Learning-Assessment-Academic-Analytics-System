package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.Enrollment;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnrollmentRepository implements Repository<Enrollment, Long> {
    private final DatabaseManager db;

    public EnrollmentRepository(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (student_id, course_id, enrolled_at) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, enrollment.getStudentId());
            ps.setLong(2, enrollment.getCourseId());
            ps.setString(3, (enrollment.getEnrolledAt() != null ? enrollment.getEnrolledAt() : LocalDateTime.now()).toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    enrollment.setId(keys.getLong(1));
                }
            }
            return enrollment;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save enrollment: " + e.getMessage(), e);
        }
    }

    public boolean existsByStudentAndCourse(Long studentId, Long courseId) {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check enrollment: " + e.getMessage(), e);
        }
    }

    public void deleteByStudentAndCourse(Long studentId, Long courseId) {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to remove enrollment: " + e.getMessage(), e);
        }
    }

    public List<Enrollment> findByCourseId(Long courseId) {
        String sql = """
                SELECT e.id, e.student_id, e.course_id, e.enrolled_at,
                       u.username AS student_username, u.full_name AS student_name,
                       c.code AS course_code, c.title AS course_title
                FROM enrollments e
                JOIN users u ON u.id = e.student_id
                JOIN courses c ON c.id = e.course_id
                WHERE e.course_id = ?
                ORDER BY u.full_name
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list enrollments for course #" + courseId + ": " + e.getMessage(), e);
        }
    }

    public List<Enrollment> findByStudentId(Long studentId) {
        String sql = """
                SELECT e.id, e.student_id, e.course_id, e.enrolled_at,
                       u.username AS student_username, u.full_name AS student_name,
                       c.code AS course_code, c.title AS course_title
                FROM enrollments e
                JOIN users u ON u.id = e.student_id
                JOIN courses c ON c.id = e.course_id
                WHERE e.student_id = ?
                ORDER BY c.code
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list enrollments for student #" + studentId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Enrollment> findById(Long id) {
        String sql = """
                SELECT e.id, e.student_id, e.course_id, e.enrolled_at,
                       u.username AS student_username, u.full_name AS student_name,
                       c.code AS course_code, c.title AS course_title
                FROM enrollments e
                JOIN users u ON u.id = e.student_id
                JOIN courses c ON c.id = e.course_id
                WHERE e.id = ?
                """;
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load enrollment #" + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Enrollment> findAll() {
        String sql = """
                SELECT e.id, e.student_id, e.course_id, e.enrolled_at,
                       u.username AS student_username, u.full_name AS student_name,
                       c.code AS course_code, c.title AS course_title
                FROM enrollments e
                JOIN users u ON u.id = e.student_id
                JOIN courses c ON c.id = e.course_id
                ORDER BY c.code, u.full_name
                """;
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list enrollments: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete enrollment #" + id + ": " + e.getMessage(), e);
        }
    }

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment(
                rs.getLong("id"),
                rs.getLong("student_id"),
                rs.getLong("course_id"),
                LocalDateTime.parse(rs.getString("enrolled_at"))
        );
        e.setStudentUsername(rs.getString("student_username"));
        e.setStudentName(rs.getString("student_name"));
        e.setCourseCode(rs.getString("course_code"));
        e.setCourseTitle(rs.getString("course_title"));
        return e;
    }
}
