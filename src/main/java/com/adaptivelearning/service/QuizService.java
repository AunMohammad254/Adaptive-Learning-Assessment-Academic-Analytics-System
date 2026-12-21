package com.adaptivelearning.service;

import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Course;
import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.QuizStatus;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.repository.QuizRepository;
import com.adaptivelearning.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles Quiz creation, editing, and publishing rules (UC-06, FR-08, FR-09, BR-04, BR-05).
 */
public class QuizService {
    private final QuizRepository quizRepository;
    private final CourseService courseService;
    private final ActivityLogService activityLogService;

    public QuizService(QuizRepository quizRepository, CourseService courseService,
                       ActivityLogService activityLogService) {
        this.quizRepository = quizRepository;
        this.courseService = courseService;
        this.activityLogService = activityLogService;
    }

    public List<Quiz> listTeacherQuizzes(User actor) {
        RoleGuard.requireRole(actor, Role.TEACHER, Role.ADMIN);
        return actor.getRole() == Role.ADMIN
                ? quizRepository.findAll()
                : quizRepository.findByTeacherId(actor.getId());
    }

    public List<Quiz> listByCourse(User actor, Long courseId) {
        RoleGuard.requireRole(actor, Role.TEACHER, Role.ADMIN);
        if (actor.getRole() == Role.TEACHER) {
            Course course = courseService.getCourseOrThrow(courseId);
            courseService.verifyTeacherOwnsCourse(actor, course);
        }
        return quizRepository.findByCourseId(courseId);
    }

    public Quiz saveDraftQuiz(User actor, Quiz quiz) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        if (quiz == null) {
            throw new ValidationException("Quiz must not be null.");
        }
        Course course = courseService.getCourseOrThrow(quiz.getCourseId());
        courseService.verifyTeacherOwnsCourse(actor, course);

        if (quiz.getId() != null) {
            Quiz existing = quizRepository.findById(quiz.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quiz.getId() + " was not found."));
            if (existing.getStatus() != QuizStatus.DRAFT) {
                throw new BusinessRuleException("FR-09", "A published quiz cannot have its questions or settings modified.");
            }
        }

        validateQuizMetadata(quiz, false);
        quiz.setStatus(QuizStatus.DRAFT);
        Quiz saved = quizRepository.save(quiz);
        saved.setCourseCode(course.getCode());
        activityLogService.record(actor, "SAVE_QUIZ_DRAFT", "Saved draft quiz: " + saved.getTitle());
        return saved;
    }

    public Quiz publishQuiz(User actor, Long quizId) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quizId + " was not found."));
        Course course = courseService.getCourseOrThrow(quiz.getCourseId());
        courseService.verifyTeacherOwnsCourse(actor, course);

        if (quiz.getStatus() != QuizStatus.DRAFT) {
            throw new BusinessRuleException("FR-09", "Quiz is already published.");
        }

        validateQuizMetadata(quiz, true);
        quiz.setStatus(QuizStatus.PUBLISHED);
        Quiz published = quizRepository.save(quiz);
        activityLogService.record(actor, "PUBLISH_QUIZ",
                "Published quiz '" + published.getTitle() + "' (" + published.getQuestions().size() + " questions, " + published.getTotalMarks() + " marks)");
        return published;
    }

    public Quiz cloneQuizAsDraft(User actor, Long quizId) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Quiz source = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quizId + " was not found."));
        Course course = courseService.getCourseOrThrow(source.getCourseId());
        courseService.verifyTeacherOwnsCourse(actor, course);

        java.time.LocalDateTime now = java.time.LocalDateTime.now().withSecond(0).withNano(0);
        Quiz clone = new Quiz(
                null,
                source.getCourseId(),
                source.getTitle() + " (Copy)",
                source.getTimeLimitMinutes(),
                now,
                now.plusDays(7),
                QuizStatus.DRAFT
        );
        clone.setQuestions(source.getQuestions());
        Quiz saved = quizRepository.save(clone);
        saved.setCourseCode(course.getCode());
        activityLogService.record(actor, "CLONE_QUIZ", "Cloned quiz '" + source.getTitle() + "' as draft #" + saved.getId());
        return saved;
    }

    public void deleteDraftQuiz(User actor, Long quizId) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quizId + " was not found."));
        Course course = courseService.getCourseOrThrow(quiz.getCourseId());
        courseService.verifyTeacherOwnsCourse(actor, course);

        if (quiz.getStatus() != QuizStatus.DRAFT) {
            throw new BusinessRuleException("FR-09", "Published quizzes cannot be deleted.");
        }
        quizRepository.deleteById(quizId);
        activityLogService.record(actor, "DELETE_QUIZ", "Deleted draft quiz: " + quiz.getTitle());
    }

    public Quiz getQuizOrThrow(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quizId + " was not found."));
    }

    private void validateQuizMetadata(Quiz quiz, boolean requireQuestions) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(quiz.getTitle())) {
            errors.put("title", "Quiz title is required.");
        }
        if (quiz.getTimeLimitMinutes() < 1 || quiz.getTimeLimitMinutes() > 180) {
            errors.put("timeLimit", "BR-04: Time limit must be between 1 and 180 minutes.");
        }
        if (quiz.getOpenAt() == null) {
            errors.put("openAt", "Open date and time are required.");
        }
        if (quiz.getCloseAt() == null) {
            errors.put("closeAt", "Close date and time are required.");
        }
        if (quiz.getOpenAt() != null && quiz.getCloseAt() != null && !quiz.getCloseAt().isAfter(quiz.getOpenAt())) {
            errors.put("closeAt", "BR-05: Close date must be after open date.");
        }
        if (requireQuestions && quiz.getQuestions().isEmpty()) {
            errors.put("questions", "BR-04: A quiz must have at least one question before publishing.");
        }
        for (Question q : quiz.getQuestions()) {
            if (!quiz.getCourseId().equals(q.getCourseId())) {
                errors.put("questions", "All quiz questions must belong to the selected course.");
                break;
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
