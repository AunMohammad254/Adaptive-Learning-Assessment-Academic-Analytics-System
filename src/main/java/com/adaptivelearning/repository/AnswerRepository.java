package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.Answer;
import com.adaptivelearning.model.AnswerStatus;
import com.adaptivelearning.model.PendingMarkingItem;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnswerRepository implements Repository<Answer, Long> {
    private final DatabaseManager db;
    private final QuestionRepository questionRepository;

    public AnswerRepository(DatabaseManager db, QuestionRepository questionRepository) {
        this.db = db;
        this.questionRepository = questionRepository;
    }

    @Override
    public Answer save(Answer answer) {
        if (answer.getId() == null) {
            String sql = """
                    INSERT INTO answers (attempt_id, question_id, student_answer, marks_awarded, max_marks, status, feedback)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(attempt_id, question_id) DO UPDATE SET
                        student_answer = excluded.student_answer,
                        marks_awarded = excluded.marks_awarded,
                        max_marks = excluded.max_marks,
                        status = excluded.status,
                        feedback = excluded.feedback
                    """;
            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, answer.getAttemptId());
                ps.setLong(2, answer.getQuestionId());
                ps.setString(3, answer.getStudentAnswer());
                if (answer.getMarksAwarded() != null) {
                    ps.setDouble(4, answer.getMarksAwarded());
                } else {
                    ps.setNull(4, Types.REAL);
                }
                ps.setDouble(5, answer.getMaxMarks());
                ps.setString(6, answer.getStatus().name());
                ps.setString(7, answer.getFeedback());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        answer.setId(keys.getLong(1));
                    }
                }
                return answer;
            } catch (SQLException e) {
                throw new DatabaseException("Failed to save answer: " + e.getMessage(), e);
            }
        } else {
            String sql = """
                    UPDATE answers
                    SET student_answer = ?, marks_awarded = ?, max_marks = ?, status = ?, feedback = ?
                    WHERE id = ?
                    """;
            try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, answer.getStudentAnswer());
                if (answer.getMarksAwarded() != null) {
                    ps.setDouble(2, answer.getMarksAwarded());
                } else {
                    ps.setNull(2, Types.REAL);
                }
                ps.setDouble(3, answer.getMaxMarks());
                ps.setString(4, answer.getStatus().name());
                ps.setString(5, answer.getFeedback());
                ps.setLong(6, answer.getId());
                ps.executeUpdate();
                return answer;
            } catch (SQLException e) {
                throw new DatabaseException("Failed to update answer #" + answer.getId() + ": " + e.getMessage(), e);
            }
        }
    }

    @Override
    public Optional<Answer> findById(Long id) {
        String sql = "SELECT * FROM answers WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load answer #" + id + ": " + e.getMessage(), e);
        }
    }

    public List<Answer> findByAttemptId(Long attemptId) {
        String sql = "SELECT * FROM answers WHERE attempt_id = ? ORDER BY id";
        List<Answer> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load answers for attempt #" + attemptId + ": " + e.getMessage(), e);
        }
    }

    public List<PendingMarkingItem> findPendingShortAnswersForTeacher(Long teacherId) {
        String sql = """
                SELECT ans.id AS ans_id, ans.attempt_id, ans.question_id, ans.student_answer,
                       ans.marks_awarded, ans.max_marks, ans.status AS ans_status, ans.feedback,
                       qz.id AS quiz_id, qz.title AS quiz_title, c.code AS course_code,
                       u.id AS student_id, u.full_name AS student_name
                FROM answers ans
                JOIN attempts att ON att.id = ans.attempt_id
                JOIN quizzes qz ON qz.id = att.quiz_id
                JOIN courses c ON c.id = qz.course_id
                JOIN users u ON u.id = att.student_id
                WHERE ans.status = 'WAITING_FOR_TEACHER'
                  AND c.teacher_id = ?
                ORDER BY att.submitted_at ASC, ans.id ASC
                """;
        List<PendingMarkingItem> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double marksVal = rs.getDouble("marks_awarded");
                    Double marksAwarded = rs.wasNull() ? null : marksVal;
                    Answer answer = new Answer(
                            rs.getLong("ans_id"),
                            rs.getLong("attempt_id"),
                            rs.getLong("question_id"),
                            rs.getString("student_answer"),
                            marksAwarded,
                            rs.getDouble("max_marks"),
                            AnswerStatus.valueOf(rs.getString("ans_status")),
                            rs.getString("feedback")
                    );
                    Question q = questionRepository.findById(answer.getQuestionId()).orElse(null);
                    if (q instanceof ShortAnswerQuestion sa) {
                        list.add(new PendingMarkingItem(
                                answer,
                                sa,
                                rs.getLong("quiz_id"),
                                rs.getString("quiz_title"),
                                rs.getString("course_code"),
                                rs.getLong("student_id"),
                                rs.getString("student_name")
                        ));
                    }
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load pending short answers: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Answer> findAll() {
        String sql = "SELECT * FROM answers ORDER BY id";
        List<Answer> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list answers: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM answers WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete answer #" + id + ": " + e.getMessage(), e);
        }
    }

    private Answer mapRow(ResultSet rs) throws SQLException {
        double marksVal = rs.getDouble("marks_awarded");
        Double marksAwarded = rs.wasNull() ? null : marksVal;
        return new Answer(
                rs.getLong("id"),
                rs.getLong("attempt_id"),
                rs.getLong("question_id"),
                rs.getString("student_answer"),
                marksAwarded,
                rs.getDouble("max_marks"),
                AnswerStatus.valueOf(rs.getString("status")),
                rs.getString("feedback")
        );
    }
}
