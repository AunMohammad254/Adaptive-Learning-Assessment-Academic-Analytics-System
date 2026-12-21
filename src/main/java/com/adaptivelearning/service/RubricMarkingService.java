package com.adaptivelearning.service;

import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.repository.AnswerRepository;
import com.adaptivelearning.repository.AttemptRepository;
import com.adaptivelearning.repository.QuizRepository;
import com.adaptivelearning.util.ValidationUtil;

import java.util.List;

/**
 * Handles Teacher rubric marking of written short answers and finalizing attempt scores (UC-09, FR-13, FR-14, BR-08).
 */
public class RubricMarkingService {
    private final AnswerRepository answerRepository;
    private final AttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final CourseService courseService;
    private final ActivityLogService activityLogService;

    public RubricMarkingService(AnswerRepository answerRepository, AttemptRepository attemptRepository,
                                QuizRepository quizRepository, CourseService courseService,
                                ActivityLogService activityLogService) {
        this.answerRepository = answerRepository;
        this.attemptRepository = attemptRepository;
        this.quizRepository = quizRepository;
        this.courseService = courseService;
        this.activityLogService = activityLogService;
    }

    public List<PendingMarkingItem> listPendingShortAnswers(User teacher) {
        RoleGuard.requireRole(teacher, Role.TEACHER);
        return answerRepository.findPendingShortAnswersForTeacher(teacher.getId());
    }

    public Answer markShortAnswer(User teacher, Long answerId, double awardedMarks, String feedback) {
        RoleGuard.requireRole(teacher, Role.TEACHER);

        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new EntityNotFoundException("Answer #" + answerId + " was not found."));
        Attempt attempt = attemptRepository.findById(answer.getAttemptId())
                .orElseThrow(() -> new EntityNotFoundException("Attempt #" + answer.getAttemptId() + " was not found."));
        Quiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + attempt.getQuizId() + " was not found."));
        Course course = courseService.getCourseOrThrow(quiz.getCourseId());
        courseService.verifyTeacherOwnsCourse(teacher, course);

        // BR-08: Marks cannot be negative or more than the question's marks
        if (Double.isNaN(awardedMarks) || awardedMarks < 0.0 || awardedMarks > answer.getMaxMarks() + 0.0001) {
            throw new BusinessRuleException("BR-08",
                    String.format("Marks must be between 0 and %.2f.", answer.getMaxMarks()));
        }

        double rounded = Math.round(awardedMarks * 100.0) / 100.0;
        answer.setMarksAwarded(rounded);
        answer.setFeedback(ValidationUtil.trimOrEmpty(feedback));
        answer.setStatus(AnswerStatus.TEACHER_GRADED);
        answerRepository.save(answer);

        // Recalculate attempt total score and finalize if all answers are marked (FR-14)
        List<Answer> allAnswers = answerRepository.findByAttemptId(attempt.getId());
        boolean anyWaiting = false;
        double total = 0.0;
        for (Answer a : allAnswers) {
            if (a.getStatus() == AnswerStatus.WAITING_FOR_TEACHER || a.getStatus() == AnswerStatus.PENDING_AUTO) {
                anyWaiting = true;
            }
            if (a.getMarksAwarded() != null) {
                total += a.getMarksAwarded();
            }
        }

        attempt.setTotalScore(Math.round(total * 100.0) / 100.0);
        attempt.setStatus(anyWaiting ? AttemptStatus.WAITING_FOR_TEACHER : AttemptStatus.GRADED);
        attemptRepository.save(attempt);

        activityLogService.record(teacher, "MARK_ANSWER",
                String.format("Marked answer #%d (%.2f/%.2f) for attempt #%d", answerId, rounded, answer.getMaxMarks(), attempt.getId()));
        return answer;
    }
}
