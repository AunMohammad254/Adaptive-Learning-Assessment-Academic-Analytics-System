package com.adaptivelearning.service;

import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.repository.QuestionRepository;
import com.adaptivelearning.util.ValidationUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the Teacher Question Bank with full validation (FR-05, FR-06, FR-07, BR-01..03, BR-09).
 */
public class QuestionBankService {
    private final QuestionRepository questionRepository;
    private final CourseService courseService;
    private final ActivityLogService activityLogService;

    public QuestionBankService(QuestionRepository questionRepository, CourseService courseService,
                               ActivityLogService activityLogService) {
        this.questionRepository = questionRepository;
        this.courseService = courseService;
        this.activityLogService = activityLogService;
    }

    public Question saveQuestion(User actor, Question question) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        if (question == null) {
            throw new ValidationException("Question must not be null.");
        }

        Course course = courseService.getCourseOrThrow(question.getCourseId());
        courseService.verifyTeacherOwnsCourse(actor, course);
        validateQuestion(question);

        // BR-09: If editing a question already used in a published quiz, save as a NEW copy.
        boolean savedAsCopy = false;
        if (question.getId() != null && questionRepository.isUsedInPublishedQuiz(question.getId())) {
            question = question.copyAsNew();
            savedAsCopy = true;
        }

        Question saved = questionRepository.save(question);
        activityLogService.record(actor, savedAsCopy ? "COPY_QUESTION" : "SAVE_QUESTION",
                "Saved " + saved.getType().getDisplayName() + " question #" + saved.getId() + " in " + course.getCode());
        return saved;
    }

    public void deleteQuestion(User actor, Long questionId) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Question existing = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Question #" + questionId + " was not found."));
        Course course = courseService.getCourseOrThrow(existing.getCourseId());
        courseService.verifyTeacherOwnsCourse(actor, course);

        if (questionRepository.isUsedInPublishedQuiz(questionId)) {
            throw new BusinessRuleException("BR-09",
                    "This question is used in a published quiz and cannot be deleted. Edit it to save as a new copy instead.");
        }

        questionRepository.deleteById(questionId);
        activityLogService.record(actor, "DELETE_QUESTION", "Deleted question #" + questionId);
    }

    public boolean isUsedInPublishedQuiz(Long questionId) {
        return questionId != null && questionRepository.isUsedInPublishedQuiz(questionId);
    }

    public List<Question> searchQuestions(User actor, Long courseId, String searchText,
                                          QuestionType type, String topic, Difficulty difficulty) {
        RoleGuard.requireRole(actor, Role.TEACHER, Role.ADMIN);
        if (actor.getRole() == Role.TEACHER && courseId != null) {
            Course course = courseService.getCourseOrThrow(courseId);
            courseService.verifyTeacherOwnsCourse(actor, course);
        }
        return questionRepository.search(courseId, searchText, type, topic, difficulty);
    }

    public List<String> getDistinctTopics(User actor, Long courseId) {
        RoleGuard.requireRole(actor, Role.TEACHER, Role.ADMIN);
        return questionRepository.findDistinctTopics(courseId);
    }

    /**
     * Bulk-imports MCQ and True/False questions from a CSV file into a teacher's course.
     * Expected columns: Type,Topic,Difficulty,Marks,Text,OptionsOrCorrect,CorrectIndex
     *   - MCQ row: MCQ,Inheritance,MEDIUM,2,Which keyword?,static|final|abstract,1
     *   - TRUE_FALSE row: TRUE_FALSE,Abstraction,EASY,1,Abstract classes hold state.,true,
     */
    public int importQuestionsFromCsv(User actor, Long courseId, Path csvFile) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Course course = courseService.getCourseOrThrow(courseId);
        courseService.verifyTeacherOwnsCourse(actor, course);

        List<String> lines;
        try {
            lines = Files.readAllLines(csvFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BusinessRuleException("CSV", "Could not read CSV file: " + e.getMessage());
        }

        int imported = 0;
        int lineNum = 0;
        for (String line : lines) {
            lineNum++;
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            if (lineNum == 1 && trimmed.toLowerCase().startsWith("type,")) continue;

            List<String> cols = parseCsvLine(trimmed);
            if (cols.size() < 6) {
                throw new ValidationException("csv", "Line " + lineNum + ": expected at least 6 CSV columns.");
            }
            QuestionType type;
            Difficulty diff;
            double marks;
            try {
                type = QuestionType.valueOf(cols.get(0).trim().toUpperCase());
                diff = Difficulty.valueOf(cols.get(2).trim().toUpperCase());
                marks = Double.parseDouble(cols.get(3).trim());
            } catch (IllegalArgumentException ex) {
                throw new ValidationException("csv", "Line " + lineNum + ": invalid Type, Difficulty, or Marks.");
            }
            String topic = cols.get(1).trim();
            String text = cols.get(4).trim();
            String optOrAns = cols.get(5).trim();

            Question q;
            if (type == QuestionType.MCQ) {
                List<String> options = Arrays.stream(optOrAns.split("\\|"))
                        .map(String::trim).filter(s -> !s.isEmpty()).toList();
                int correctIdx = cols.size() >= 7 && !cols.get(6).isBlank() ? Integer.parseInt(cols.get(6).trim()) : -1;
                q = new MCQQuestion(null, courseId, text, topic, diff, marks, options, correctIdx);
            } else if (type == QuestionType.TRUE_FALSE) {
                Boolean ans = "true".equalsIgnoreCase(optOrAns) ? Boolean.TRUE
                        : ("false".equalsIgnoreCase(optOrAns) ? Boolean.FALSE : null);
                q = new TrueFalseQuestion(null, courseId, text, topic, diff, marks, ans);
            } else {
                throw new ValidationException("csv", "Line " + lineNum + ": CSV import supports MCQ and TRUE_FALSE types.");
            }

            validateQuestion(q);
            questionRepository.save(q);
            imported++;
        }

        if (imported > 0) {
            activityLogService.record(actor, "IMPORT_QUESTIONS",
                    "Imported " + imported + " questions into " + course.getCode() + " from CSV");
        }
        return imported;
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        result.add(current.toString());
        return result;
    }

    public void validateQuestion(Question question) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (question.getCourseId() == null) {
            errors.put("course", "Please select a course.");
        }
        if (ValidationUtil.isBlank(question.getText())) {
            errors.put("text", "Question text is required.");
        }
        if (ValidationUtil.isBlank(question.getTopic())) {
            errors.put("topic", "Topic is required.");
        }
        if (question.getDifficulty() == null) {
            errors.put("difficulty", "Difficulty is required.");
        }
        if (question.getMarks() <= 0) {
            errors.put("marks", "Marks must be greater than 0.");
        }

        if (question instanceof MCQQuestion mcq) {
            List<String> opts = mcq.getOptions();
            long nonBlankCount = opts.stream().filter(o -> !ValidationUtil.isBlank(o)).count();
            if (opts.size() < 2 || opts.size() > 6 || nonBlankCount != opts.size()) {
                errors.put("options", "BR-01: An MCQ must have 2 to 6 non-empty options.");
            }
            if (mcq.getCorrectOptionIndex() < 0 || mcq.getCorrectOptionIndex() >= opts.size()) {
                errors.put("correctOption", "BR-01: Please select exactly one correct option.");
            }
        } else if (question instanceof TrueFalseQuestion tf) {
            if (tf.getCorrectAnswer() == null) {
                errors.put("correctAnswer", "BR-02: Please select True or False as the correct answer.");
            }
        } else if (question instanceof ShortAnswerQuestion sa) {
            Rubric rubric = sa.getRubric();
            if (rubric == null || rubric.isEmpty()) {
                errors.put("rubric", "BR-03: A Short Answer question must have at least one rubric criterion.");
            } else {
                for (RubricCriterion c : rubric.getCriteria()) {
                    if (ValidationUtil.isBlank(c.getDescription()) || c.getMaxMarks() <= 0) {
                        errors.put("rubric", "BR-03: Every rubric criterion needs a description and marks > 0.");
                        break;
                    }
                }
                if (!errors.containsKey("rubric") && Math.abs(rubric.getTotalMaxMarks() - question.getMarks()) > 0.001) {
                    errors.put("rubric", String.format(
                            "BR-03: Rubric criteria marks (%.2f) must add up to the question's marks (%.2f).",
                            rubric.getTotalMaxMarks(), question.getMarks()));
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
