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
