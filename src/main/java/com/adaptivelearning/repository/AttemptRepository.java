package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.Answer;
import com.adaptivelearning.model.AnswerStatus;
import com.adaptivelearning.model.Attempt;
import com.adaptivelearning.model.AttemptStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class AttemptRepository implements Repository<Attempt, Long> {
    private final DatabaseManager db;

    public AttemptRepository(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public Attempt save(Attempt attempt) {
        if (attempt.getId() == null) {
            String sql = """
                    INSERT INTO attempts (quiz_id, student_id, started_at, submitted_at, status, total_score, max_score)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, attempt.getQuizId());
                ps.setLong(2, attempt.getStudentId());
                ps.setString(3, attempt.getStartedAt().toString());
                ps.setString(4, attempt.getSubmittedAt() != null ? attempt.getSubmittedAt().toString() : null);
                ps.setString(5, attempt.getStatus().name());
                ps.setDouble(6, attempt.getTotalScore());
                ps.setDouble(7, attempt.getMaxScore());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        attempt.setId(keys.getLong(1));
                    }
                }
                return attempt;
            } catch (SQLException e) {
                throw new DatabaseException("Failed to create attempt: " + e.getMessage(), e);
            }
        } else {
            String sql = """
                    UPDATE attempts
                    SET submitted_at = ?, status = ?, total_score = ?, max_score = ?
                    WHERE id = ?
                    """;
            try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, attempt.getSubmittedAt() != null ? attempt.getSubmittedAt().toString() : null);
                ps.setString(2, attempt.getStatus().name());
                ps.setDouble(3, attempt.getTotalScore());
                ps.setDouble(4, attempt.getMaxScore());
                ps.setLong(5, attempt.getId());
                ps.executeUpdate();
                return attempt;
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update attempt #" + attempt.getId() + ": " + e.getMessage(), e);
            }
        }
    }

    public boolean existsByQuizAndStudent(Long quizId, Long studentId) {
        String sql = "SELECT 1 FROM attempts WHERE quiz_id = ? AND student_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, quizId);
            ps.setLong(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check existing attempt: " + e.getMessage(), e);
        }
    }

    public Optional<Attempt> findByQuizAndStudent(Long quizId, Long studentId) {
        String sql = baseSelect() + " WHERE a.quiz_id = ? AND a.student_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, quizId);
            ps.setLong(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(hydrateAttempt(conn, rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load attempt: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Attempt> findById(Long id) {
        String sql = baseSelect() + " WHERE a.id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(hydrateAttempt(conn, rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load attempt #" + id + ": " + e.getMessage(), e);
        }
    }

    public List<Attempt> findByStudentId(Long studentId) {
        String sql = baseSelect() + " WHERE a.student_id = ? ORDER BY a.started_at DESC";
        return queryAttemptsWithBatchedAnswers(sql, ps -> ps.setLong(1, studentId));
    }

    public List<Attempt> findByQuizId(Long quizId) {
        String sql = baseSelect() + " WHERE a.quiz_id = ? ORDER BY a.submitted_at DESC";
        return queryAttemptsWithBatchedAnswers(sql, ps -> ps.setLong(1, quizId));
    }

    @Override
    public List<Attempt> findAll() {
        String sql = baseSelect() + " ORDER BY a.started_at DESC";
        return queryAttemptsWithBatchedAnswers(sql, ps -> {});
    }

    private List<Attempt> queryAttemptsWithBatchedAnswers(String sql, StatementBinder binder) {
        List<Attempt> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAttemptHeader(rs));
                }
            }
            if (!list.isEmpty()) {
                Map<Long, List<Answer>> byAttempt = loadAnswersForAttempts(conn, list);
                for (Attempt a : list) {
                    a.setAnswers(byAttempt.getOrDefault(a.getId(), List.of()));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load attempts: " + e.getMessage(), e);
        }
    }

    private Map<Long, List<Answer>> loadAnswersForAttempts(Connection conn, List<Attempt> attempts) throws SQLException {
        String placeholders = String.join(",", attempts.stream().map(a -> "?").toList());
        String ansSql = "SELECT * FROM answers WHERE attempt_id IN (" + placeholders + ") ORDER BY id";
        Map<Long, List<Answer>> grouped = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(ansSql)) {
            for (int i = 0; i < attempts.size(); i++) {
                ps.setLong(i + 1, attempts.get(i).getId());
            }
            try (ResultSet ars = ps.executeQuery()) {
                while (ars.next()) {
                    double marksVal = ars.getDouble("marks_awarded");
                    Double marksAwarded = ars.wasNull() ? null : marksVal;
                    Answer ans = new Answer(
                            ars.getLong("id"),
                            ars.getLong("attempt_id"),
                            ars.getLong("question_id"),
                            ars.getString("student_answer"),
                            marksAwarded,
                            ars.getDouble("max_marks"),
                            AnswerStatus.valueOf(ars.getString("status")),
                            ars.getString("feedback")
                    );
                    grouped.computeIfAbsent(ans.getAttemptId(), k -> new ArrayList<>()).add(ans);
                }
            }
        }
        return grouped;
    }

    private Attempt mapAttemptHeader(ResultSet rs) throws SQLException {
        String subStr = rs.getString("submitted_at");
        Attempt a = new Attempt(
                rs.getLong("id"),
                rs.getLong("quiz_id"),
                rs.getLong("student_id"),
                LocalDateTime.parse(rs.getString("started_at")),
                subStr != null ? LocalDateTime.parse(subStr) : null,
                AttemptStatus.valueOf(rs.getString("status")),
                rs.getDouble("total_score"),
                rs.getDouble("max_score")
        );
        a.setQuizTitle(rs.getString("quiz_title"));
        a.setCourseCode(rs.getString("course_code"));
        a.setStudentName(rs.getString("student_name"));
        return a;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    public Map<Long, Double> findPassRatesByTeacherId(Long teacherId) {
        String sql = """
                SELECT a.quiz_id,
                       100.0 * SUM(CASE WHEN a.max_score > 0 AND (a.total_score / a.max_score) >= 0.5 THEN 1 ELSE 0 END)
                       / COUNT(*) AS pass_rate
                FROM attempts a
                JOIN quizzes q ON q.id = a.quiz_id
                JOIN courses c ON c.id = q.course_id
                WHERE c.teacher_id = ? AND a.status = 'GRADED'
                GROUP BY a.quiz_id
                """;
        Map<Long, Double> rates = new LinkedHashMap<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rates.put(rs.getLong("quiz_id"), Math.round(rs.getDouble("pass_rate") * 100.0) / 100.0);
                }
            }
            return rates;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to aggregate teacher quiz pass rates: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM attempts WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete attempt #" + id + ": " + e.getMessage(), e);
        }
    }

    private String baseSelect() {
        return """
                SELECT a.*, q.title AS quiz_title, c.code AS course_code, u.full_name AS student_name
                FROM attempts a
                JOIN quizzes q ON q.id = a.quiz_id
                JOIN courses c ON c.id = q.course_id
                JOIN users u ON u.id = a.student_id
                """;
    }

    private Attempt hydrateAttempt(Connection conn, ResultSet rs) throws SQLException {
        String subStr = rs.getString("submitted_at");
        Attempt a = new Attempt(
                rs.getLong("id"),
                rs.getLong("quiz_id"),
                rs.getLong("student_id"),
                LocalDateTime.parse(rs.getString("started_at")),
                subStr != null ? LocalDateTime.parse(subStr) : null,
                AttemptStatus.valueOf(rs.getString("status")),
                rs.getDouble("total_score"),
                rs.getDouble("max_score")
        );
        a.setQuizTitle(rs.getString("quiz_title"));
        a.setCourseCode(rs.getString("course_code"));
        a.setStudentName(rs.getString("student_name"));

        List<Answer> answers = new ArrayList<>();
        String ansSql = "SELECT * FROM answers WHERE attempt_id = ? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(ansSql)) {
            ps.setLong(1, a.getId());
            try (ResultSet ars = ps.executeQuery()) {
                while (ars.next()) {
                    double marksVal = ars.getDouble("marks_awarded");
                    Double marksAwarded = ars.wasNull() ? null : marksVal;
                    answers.add(new Answer(
                            ars.getLong("id"),
                            ars.getLong("attempt_id"),
                            ars.getLong("question_id"),
                            ars.getString("student_answer"),
                            marksAwarded,
                            ars.getDouble("max_marks"),
                            AnswerStatus.valueOf(ars.getString("status")),
                            ars.getString("feedback")
                    ));
                }
            }
        }
        a.setAnswers(answers);
        return a;
    }
}
