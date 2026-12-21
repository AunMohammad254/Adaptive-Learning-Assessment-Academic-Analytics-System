package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;
import com.adaptivelearning.model.Difficulty;
import com.adaptivelearning.model.QuestionType;
import com.adaptivelearning.model.Rubric;
import com.adaptivelearning.model.RubricCriterion;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;

import java.sql.*;
import java.util.*;

public class QuestionRepository implements Repository<Question, Long> {
    private final DatabaseManager db;

    public QuestionRepository(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public Question save(Question question) {
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (question.getId() == null) {
                    String sql = """
                            INSERT INTO questions (course_id, type, text, topic, difficulty, marks, correct_bool, archived)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, question.getCourseId());
                        ps.setString(2, question.getType().name());
                        ps.setString(3, question.getText());
                        ps.setString(4, question.getTopic());
                        ps.setString(5, question.getDifficulty().name());
                        ps.setDouble(6, question.getMarks());
                        if (question instanceof TrueFalseQuestion tf && tf.getCorrectAnswer() != null) {
                            ps.setInt(7, tf.getCorrectAnswer() ? 1 : 0);
                        } else {
                            ps.setNull(7, Types.INTEGER);
                        }
                        ps.setInt(8, question.isArchived() ? 1 : 0);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                question.setId(keys.getLong(1));
                            }
                        }
                    }
                } else {
                    String sql = """
                            UPDATE questions
                            SET course_id = ?, type = ?, text = ?, topic = ?, difficulty = ?, marks = ?, correct_bool = ?, archived = ?
                            WHERE id = ?
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setLong(1, question.getCourseId());
                        ps.setString(2, question.getType().name());
                        ps.setString(3, question.getText());
                        ps.setString(4, question.getTopic());
                        ps.setString(5, question.getDifficulty().name());
                        ps.setDouble(6, question.getMarks());
                        if (question instanceof TrueFalseQuestion tf && tf.getCorrectAnswer() != null) {
                            ps.setInt(7, tf.getCorrectAnswer() ? 1 : 0);
                        } else {
                            ps.setNull(7, Types.INTEGER);
                        }
                        ps.setInt(8, question.isArchived() ? 1 : 0);
                        ps.setLong(9, question.getId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement delOpt = conn.prepareStatement("DELETE FROM mcq_options WHERE question_id = ?")) {
                        delOpt.setLong(1, question.getId());
                        delOpt.executeUpdate();
                    }
                    try (PreparedStatement delRub = conn.prepareStatement("DELETE FROM rubric_criteria WHERE question_id = ?")) {
                        delRub.setLong(1, question.getId());
                        delRub.executeUpdate();
                    }
                }

                if (question instanceof MCQQuestion mcq) {
                    String optSql = "INSERT INTO mcq_options (question_id, option_order, option_text, is_correct) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(optSql)) {
                        List<String> opts = mcq.getOptions();
                        for (int i = 0; i < opts.size(); i++) {
                            ps.setLong(1, question.getId());
                            ps.setInt(2, i);
                            ps.setString(3, opts.get(i));
                            ps.setInt(4, i == mcq.getCorrectOptionIndex() ? 1 : 0);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                } else if (question instanceof ShortAnswerQuestion sa && sa.getRubric() != null) {
                    String rubSql = "INSERT INTO rubric_criteria (question_id, criterion_order, description, max_marks) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(rubSql)) {
                        List<RubricCriterion> criteria = sa.getRubric().getCriteria();
                        for (int i = 0; i < criteria.size(); i++) {
                            RubricCriterion c = criteria.get(i);
                            ps.setLong(1, question.getId());
                            ps.setInt(2, i);
                            ps.setString(3, c.getDescription());
                            ps.setDouble(4, c.getMaxMarks());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                conn.commit();
                return question;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save question: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Question> findById(Long id) {
        String sql = "SELECT * FROM questions WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(hydrateQuestion(conn, rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load question #" + id + ": " + e.getMessage(), e);
        }
    }

    public Map<Long, Question> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> distinctIds = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (distinctIds.isEmpty()) {
            return Collections.emptyMap();
        }
        String placeholders = String.join(",", distinctIds.stream().map(id -> "?").toList());
        String sql = "SELECT * FROM questions WHERE id IN (" + placeholders + ")";
        List<Question> loaded = queryBatched(sql, ps -> {
            for (int i = 0; i < distinctIds.size(); i++) {
                ps.setLong(i + 1, distinctIds.get(i));
            }
        });
        Map<Long, Question> result = new LinkedHashMap<>();
        for (Question q : loaded) {
            result.put(q.getId(), q);
        }
        return result;
    }

    @Override
    public List<Question> findAll() {
        return queryBatched("SELECT * FROM questions WHERE archived = 0 ORDER BY id DESC", ps -> {});
    }

    public List<Question> findByCourseId(Long courseId) {
        return queryBatched("SELECT * FROM questions WHERE course_id = ? AND archived = 0 ORDER BY id DESC",
                ps -> ps.setLong(1, courseId));
    }

    public List<Question> search(Long courseId, String searchText, QuestionType type, String topic, Difficulty difficulty) {
        StringBuilder sql = new StringBuilder("SELECT * FROM questions WHERE archived = 0");
        List<Object> params = new ArrayList<>();
        if (courseId != null) {
            sql.append(" AND course_id = ?");
            params.add(courseId);
        }
        if (searchText != null && !searchText.isBlank()) {
            sql.append(" AND (LOWER(text) LIKE ? OR LOWER(topic) LIKE ?)");
            String like = "%" + searchText.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type.name());
        }
        if (topic != null && !topic.isBlank()) {
            sql.append(" AND LOWER(topic) = LOWER(?)");
            params.add(topic.trim());
        }
        if (difficulty != null) {
            sql.append(" AND difficulty = ?");
            params.add(difficulty.name());
        }
        sql.append(" ORDER BY id DESC");

        return queryBatched(sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        });
    }

    public List<Question> findPracticeQuestionsForTopic(List<Long> courseIds, String topic, int limit) {
        if (courseIds == null || courseIds.isEmpty()) {
            return List.of();
        }
        String placeholders = String.join(",", courseIds.stream().map(id -> "?").toList());
        String sql = "SELECT * FROM questions WHERE archived = 0 AND course_id IN (" + placeholders + ") " +
                "AND LOWER(topic) = LOWER(?) ORDER BY CASE difficulty WHEN 'EASY' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END, id LIMIT ?";
        return queryBatched(sql, ps -> {
            int idx = 1;
            for (Long cid : courseIds) {
                ps.setLong(idx++, cid);
            }
            ps.setString(idx++, topic);
            ps.setInt(idx, limit);
        });
    }

    private List<Question> queryBatched(String sql, StatementBinder binder) {
        List<Question> list = new ArrayList<>();
        List<Long> mcqIds = new ArrayList<>();
        List<Long> saIds = new ArrayList<>();
        Map<Long, MCQQuestion> mcqById = new HashMap<>();
        Map<Long, ShortAnswerQuestion> saById = new HashMap<>();

        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long id = rs.getLong("id");
                    Long courseId = rs.getLong("course_id");
                    QuestionType type = QuestionType.valueOf(rs.getString("type"));
                    String text = rs.getString("text");
                    String topic = rs.getString("topic");
                    Difficulty difficulty = Difficulty.valueOf(rs.getString("difficulty"));
                    double marks = rs.getDouble("marks");
                    boolean archived = rs.getInt("archived") == 1;

                    Question q = switch (type) {
                        case MCQ -> {
                            MCQQuestion mcq = new MCQQuestion(id, courseId, text, topic, difficulty, marks, List.of(), -1);
                            mcqIds.add(id);
                            mcqById.put(id, mcq);
                            yield mcq;
                        }
                        case TRUE_FALSE -> {
                            int rawBool = rs.getInt("correct_bool");
                            Boolean correct = rs.wasNull() ? null : (rawBool == 1);
                            yield new TrueFalseQuestion(id, courseId, text, topic, difficulty, marks, correct);
                        }
                        case SHORT_ANSWER -> {
                            ShortAnswerQuestion sa = new ShortAnswerQuestion(id, courseId, text, topic, difficulty, marks, new Rubric());
                            saIds.add(id);
                            saById.put(id, sa);
                            yield sa;
                        }
                    };
                    q.setArchived(archived);
                    list.add(q);
                }
            }

            // Batch-load MCQ options in 1 query (eliminates N+1)
            if (!mcqIds.isEmpty()) {
                String ph = String.join(",", mcqIds.stream().map(i -> "?").toList());
                String optSql = "SELECT question_id, option_text, is_correct FROM mcq_options " +
                        "WHERE question_id IN (" + ph + ") ORDER BY question_id, option_order";
                Map<Long, List<String>> optsMap = new HashMap<>();
                Map<Long, Integer> correctMap = new HashMap<>();
                try (PreparedStatement ops = conn.prepareStatement(optSql)) {
                    for (int i = 0; i < mcqIds.size(); i++) ops.setLong(i + 1, mcqIds.get(i));
                    try (ResultSet ors = ops.executeQuery()) {
                        while (ors.next()) {
                            Long qid = ors.getLong("question_id");
                            List<String> opts = optsMap.computeIfAbsent(qid, k -> new ArrayList<>());
                            if (ors.getInt("is_correct") == 1) {
                                correctMap.put(qid, opts.size());
                            }
                            opts.add(ors.getString("option_text"));
                        }
                    }
                }
                for (Map.Entry<Long, MCQQuestion> e : mcqById.entrySet()) {
                    e.getValue().setOptions(optsMap.getOrDefault(e.getKey(), List.of()));
                    e.getValue().setCorrectOptionIndex(correctMap.getOrDefault(e.getKey(), -1));
                }
            }

            // Batch-load Short Answer rubrics in 1 query (eliminates N+1)
            if (!saIds.isEmpty()) {
                String ph = String.join(",", saIds.stream().map(i -> "?").toList());
                String rubSql = "SELECT id, question_id, description, max_marks FROM rubric_criteria " +
                        "WHERE question_id IN (" + ph + ") ORDER BY question_id, criterion_order";
                Map<Long, List<RubricCriterion>> critMap = new HashMap<>();
                try (PreparedStatement rps = conn.prepareStatement(rubSql)) {
                    for (int i = 0; i < saIds.size(); i++) rps.setLong(i + 1, saIds.get(i));
                    try (ResultSet rrs = rps.executeQuery()) {
                        while (rrs.next()) {
                            Long qid = rrs.getLong("question_id");
                            critMap.computeIfAbsent(qid, k -> new ArrayList<>())
                                    .add(new RubricCriterion(rrs.getLong("id"), rrs.getString("description"), rrs.getDouble("max_marks")));
                        }
                    }
                }
                for (Map.Entry<Long, ShortAnswerQuestion> e : saById.entrySet()) {
                    e.getValue().setRubric(new Rubric(critMap.getOrDefault(e.getKey(), List.of())));
                }
            }

            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load questions: " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    public boolean isUsedInPublishedQuiz(Long questionId) {
        String sql = """
                SELECT 1
                FROM quiz_questions qq
                JOIN quizzes q ON q.id = qq.quiz_id
                WHERE qq.question_id = ? AND q.status IN ('PUBLISHED', 'CLOSED')
                LIMIT 1
                """;
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check question usage: " + e.getMessage(), e);
        }
    }

    public List<String> findDistinctTopics(Long courseId) {
        String sql = courseId != null
                ? "SELECT DISTINCT topic FROM questions WHERE archived = 0 AND course_id = ? ORDER BY topic"
                : "SELECT DISTINCT topic FROM questions WHERE archived = 0 ORDER BY topic";
        List<String> topics = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (courseId != null) {
                ps.setLong(1, courseId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    topics.add(rs.getString("topic"));
                }
            }
            return topics;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load distinct topics: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete question #" + id + ": " + e.getMessage(), e);
        }
    }

    Question hydrateQuestion(Connection conn, ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long courseId = rs.getLong("course_id");
        QuestionType type = QuestionType.valueOf(rs.getString("type"));
        String text = rs.getString("text");
        String topic = rs.getString("topic");
        Difficulty difficulty = Difficulty.valueOf(rs.getString("difficulty"));
        double marks = rs.getDouble("marks");
        boolean archived = rs.getInt("archived") == 1;

        Question q;
        switch (type) {
            case MCQ -> {
                List<String> opts = new ArrayList<>();
                int correctIdx = -1;
                String optSql = "SELECT option_order, option_text, is_correct FROM mcq_options WHERE question_id = ? ORDER BY option_order";
                try (PreparedStatement ps = conn.prepareStatement(optSql)) {
                    ps.setLong(1, id);
                    try (ResultSet ors = ps.executeQuery()) {
                        int i = 0;
                        while (ors.next()) {
                            opts.add(ors.getString("option_text"));
                            if (ors.getInt("is_correct") == 1) {
                                correctIdx = i;
                            }
                            i++;
                        }
                    }
                }
                q = new MCQQuestion(id, courseId, text, topic, difficulty, marks, opts, correctIdx);
            }
            case TRUE_FALSE -> {
                int rawBool = rs.getInt("correct_bool");
                Boolean correct = rs.wasNull() ? null : (rawBool == 1);
                q = new TrueFalseQuestion(id, courseId, text, topic, difficulty, marks, correct);
            }
            case SHORT_ANSWER -> {
                List<RubricCriterion> criteria = new ArrayList<>();
                String rubSql = "SELECT id, description, max_marks FROM rubric_criteria WHERE question_id = ? ORDER BY criterion_order";
                try (PreparedStatement ps = conn.prepareStatement(rubSql)) {
                    ps.setLong(1, id);
                    try (ResultSet rrs = ps.executeQuery()) {
                        while (rrs.next()) {
                            criteria.add(new RubricCriterion(
                                    rrs.getLong("id"),
                                    rrs.getString("description"),
                                    rrs.getDouble("max_marks")
                            ));
                        }
                    }
                }
                q = new ShortAnswerQuestion(id, courseId, text, topic, difficulty, marks, new Rubric(criteria));
            }
            default -> throw new IllegalStateException("Unsupported question type: " + type);
        }
        q.setArchived(archived);
        return q;
    }
}
