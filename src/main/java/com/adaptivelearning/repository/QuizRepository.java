package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.QuizStatus;
import com.adaptivelearning.model.question.Question;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizRepository implements Repository<Quiz, Long> {
    private final DatabaseManager db;
    private final QuestionRepository questionRepository;

    public QuizRepository(DatabaseManager db, QuestionRepository questionRepository) {
        this.db = db;
        this.questionRepository = questionRepository;
    }

    @Override
    public Quiz save(Quiz quiz) {
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (quiz.getId() == null) {
                    String sql = """
                            INSERT INTO quizzes (course_id, title, time_limit_minutes, open_at, close_at, status)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, quiz.getCourseId());
                        ps.setString(2, quiz.getTitle());
                        ps.setInt(3, quiz.getTimeLimitMinutes());
                        ps.setString(4, quiz.getOpenAt().toString());
                        ps.setString(5, quiz.getCloseAt().toString());
                        ps.setString(6, quiz.getStatus().name());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                quiz.setId(keys.getLong(1));
                            }
                        }
                    }
                } else {
                    String sql = """
                            UPDATE quizzes
                            SET course_id = ?, title = ?, time_limit_minutes = ?, open_at = ?, close_at = ?, status = ?
                            WHERE id = ?
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setLong(1, quiz.getCourseId());
                        ps.setString(2, quiz.getTitle());
                        ps.setInt(3, quiz.getTimeLimitMinutes());
                        ps.setString(4, quiz.getOpenAt().toString());
                        ps.setString(5, quiz.getCloseAt().toString());
                        ps.setString(6, quiz.getStatus().name());
                        ps.setLong(7, quiz.getId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM quiz_questions WHERE quiz_id = ?")) {
                        del.setLong(1, quiz.getId());
                        del.executeUpdate();
                    }
                }

                List<Question> questions = quiz.getQuestions();
                if (!questions.isEmpty()) {
                    String linkSql = "INSERT INTO quiz_questions (quiz_id, question_id, question_order) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(linkSql)) {
                        for (int i = 0; i < questions.size(); i++) {
                            ps.setLong(1, quiz.getId());
                            ps.setLong(2, questions.get(i).getId());
                            ps.setInt(3, i);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                conn.commit();
                return quiz;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save quiz '" + quiz.getTitle() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Quiz> findById(Long id) {
        String sql = """
                SELECT q.*, c.code AS course_code
                FROM quizzes q
                JOIN courses c ON c.id = q.course_id
                WHERE q.id = ?
                """;
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(hydrateQuiz(conn, rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load quiz #" + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Quiz> findAll() {
        String sql = """
                SELECT q.*, c.code AS course_code
                FROM quizzes q
                JOIN courses c ON c.id = q.course_id
                ORDER BY q.id DESC
                """;
        List<Quiz> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(hydrateQuiz(conn, rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list quizzes: " + e.getMessage(), e);
        }
    }

    public List<Quiz> findByCourseId(Long courseId) {
        String sql = """
                SELECT q.*, c.code AS course_code
                FROM quizzes q
                JOIN courses c ON c.id = q.course_id
                WHERE q.course_id = ?
                ORDER BY q.id DESC
                """;
        List<Quiz> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(hydrateQuiz(conn, rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list quizzes for course #" + courseId + ": " + e.getMessage(), e);
        }
    }

    public List<Quiz> findByTeacherId(Long teacherId) {
        String sql = """
                SELECT q.*, c.code AS course_code
                FROM quizzes q
                JOIN courses c ON c.id = q.course_id
                WHERE c.teacher_id = ?
                ORDER BY q.id DESC
                """;
        List<Quiz> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(hydrateQuiz(conn, rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list teacher quizzes: " + e.getMessage(), e);
        }
    }

    public List<Quiz> findPublishedForStudent(Long studentId) {
        String sql = """
                SELECT q.*, c.code AS course_code
                FROM quizzes q
                JOIN courses c ON c.id = q.course_id
                JOIN enrollments e ON e.course_id = c.id
                WHERE e.student_id = ? AND c.archived = 0 AND q.status IN ('PUBLISHED', 'CLOSED')
                ORDER BY q.open_at DESC
                """;
        List<Quiz> list = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(hydrateQuiz(conn, rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list published quizzes for student #" + studentId + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete quiz #" + id + ": " + e.getMessage(), e);
        }
    }

    private Quiz hydrateQuiz(Connection conn, ResultSet rs) throws SQLException {
        Quiz quiz = new Quiz(
                rs.getLong("id"),
                rs.getLong("course_id"),
                rs.getString("title"),
                rs.getInt("time_limit_minutes"),
                LocalDateTime.parse(rs.getString("open_at")),
                LocalDateTime.parse(rs.getString("close_at")),
                QuizStatus.valueOf(rs.getString("status"))
        );
        quiz.setCourseCode(rs.getString("course_code"));

        List<Question> questions = new ArrayList<>();
        String qSql = """
                SELECT q.*
                FROM quiz_questions qq
                JOIN questions q ON q.id = qq.question_id
                WHERE qq.quiz_id = ?
                ORDER BY qq.question_order
                """;
        try (PreparedStatement ps = conn.prepareStatement(qSql)) {
            ps.setLong(1, quiz.getId());
            try (ResultSet qrs = ps.executeQuery()) {
                while (qrs.next()) {
                    questions.add(questionRepository.hydrateQuestion(conn, qrs));
                }
            }
        }
        quiz.setQuestions(questions);
        return quiz;
    }
}
