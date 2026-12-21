package com.adaptivelearning.service;

import com.adaptivelearning.exception.AuthorizationException;
import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages timed student quiz attempts and polymorphic auto-grading (UC-07, UC-08, FR-10..12, BR-06, BR-07).
 */
public class QuizAttemptService {
    private final QuizRepository quizRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttemptRepository attemptRepository;
    private final AnswerRepository answerRepository;
    private final ActivityLogService activityLogService;

    public QuizAttemptService(QuizRepository quizRepository, CourseRepository courseRepository,
                              EnrollmentRepository enrollmentRepository, AttemptRepository attemptRepository,
                              AnswerRepository answerRepository, ActivityLogService activityLogService) {
        this.quizRepository = quizRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.activityLogService = activityLogService;
    }

    public List<Quiz> listAvailableQuizzesForStudent(User student) {
        RoleGuard.requireRole(student, Role.STUDENT);
        return quizRepository.findPublishedForStudent(student.getId());
    }

    public Optional<Attempt> findStudentAttemptForQuiz(User student, Long quizId) {
        RoleGuard.requireRole(student, Role.STUDENT);
        return attemptRepository.findByQuizAndStudent(quizId, student.getId());
    }

    public Attempt startAttempt(User student, Long quizId, LocalDateTime now) {
        RoleGuard.requireRole(student, Role.STUDENT);
        LocalDateTime currentTime = now != null ? now : LocalDateTime.now();

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + quizId + " was not found."));
        Course course = courseRepository.findById(quiz.getCourseId())
                .orElseThrow(() -> new EntityNotFoundException("Course #" + quiz.getCourseId() + " was not found."));

        if (course.isArchived()) {
            throw new BusinessRuleException("BR-06", "This course is archived and its quizzes are unavailable.");
        }
        if (!enrollmentRepository.existsByStudentAndCourse(student.getId(), quiz.getCourseId())) {
            throw new BusinessRuleException("BR-06", "You are not enrolled in " + course.getCode() + ".");
        }
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new BusinessRuleException("BR-06", "This quiz is not currently published.");
        }
        if (!quiz.isOpenAt(currentTime)) {
            if (currentTime.isBefore(quiz.getOpenAt())) {
                throw new BusinessRuleException("BR-06", "This quiz is not open yet.");
            }
            throw new BusinessRuleException("BR-06", "This quiz has already closed.");
        }
        if (attemptRepository.existsByQuizAndStudent(quizId, student.getId())) {
            throw new BusinessRuleException("BR-07", "You have already attempted this quiz.");
        }

        Attempt attempt = new Attempt(null, quizId, student.getId(), currentTime, null,
                AttemptStatus.IN_PROGRESS, 0.0, quiz.getTotalMarks());
        attempt.setQuizTitle(quiz.getTitle());
        attempt.setCourseCode(course.getCode());
        attempt.setStudentName(student.getFullName());
        return attemptRepository.save(attempt);
    }

    /**
     * Persists a student's in-progress answer immediately to SQLite for crash-safe auto-save.
     */
    public void saveDraftAnswer(User student, Long attemptId, Long questionId, double maxMarks, String rawResponse) {
        RoleGuard.requireRole(student, Role.STUDENT);
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new EntityNotFoundException("Attempt #" + attemptId + " was not found."));
        if (!attempt.getStudentId().equals(student.getId()) || attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            return;
        }
        answerRepository.save(new Answer(
                null, attemptId, questionId, rawResponse != null ? rawResponse : "",
                null, maxMarks, AnswerStatus.PENDING_AUTO, null
        ));
    }

    public Attempt submitAttempt(User student, Long attemptId, Map<Long, String> submittedAnswers, LocalDateTime submitTime) {
        RoleGuard.requireRole(student, Role.STUDENT);
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new EntityNotFoundException("Attempt #" + attemptId + " was not found."));
        if (!attempt.getStudentId().equals(student.getId())) {
            throw new AuthorizationException("You can only submit your own quiz attempt.");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BusinessRuleException("BR-07", "This attempt has already been submitted.");
        }

        Quiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz #" + attempt.getQuizId() + " was not found."));

        double autoScore = 0.0;
        boolean hasShortAnswers = false;
        List<Answer> savedAnswers = new ArrayList<>();

        for (Question q : quiz.getQuestions()) {
            String rawResponse = submittedAnswers != null ? submittedAnswers.getOrDefault(q.getId(), "") : "";
            if (q.isAutoGradable()) {
                // Runtime polymorphism: MCQQuestion or TrueFalseQuestion grades itself (FR-12)
                double earned = q.grade(rawResponse);
                autoScore += earned;
                String feedback = earned > 0 ? "Correct" : "Incorrect (Expected: " + q.getCorrectAnswerSummary() + ")";
                Answer saved = answerRepository.save(new Answer(
                        null, attempt.getId(), q.getId(), rawResponse, earned, q.getMarks(),
                        AnswerStatus.AUTO_GRADED, feedback));
                savedAnswers.add(saved);
            } else {
                hasShortAnswers = true;
                Answer saved = answerRepository.save(new Answer(
                        null, attempt.getId(), q.getId(), rawResponse, null, q.getMarks(),
                        AnswerStatus.WAITING_FOR_TEACHER, "Waiting for teacher"));
                savedAnswers.add(saved);
            }
        }

        attempt.setSubmittedAt(submitTime != null ? submitTime : LocalDateTime.now());
        attempt.setTotalScore(Math.round(autoScore * 100.0) / 100.0);
        attempt.setMaxScore(quiz.getTotalMarks());
        attempt.setStatus(hasShortAnswers ? AttemptStatus.WAITING_FOR_TEACHER : AttemptStatus.GRADED);
        attemptRepository.save(attempt);
        attempt.setAnswers(savedAnswers);

        activityLogService.record(student, "SUBMIT_ATTEMPT",
                "Submitted quiz '" + quiz.getTitle() + "' (" + attempt.getStatus() + ")");
        return attempt;
    }

    public Attempt getAttemptDetails(User actor, Long attemptId) {
        RoleGuard.requireRole(actor, Role.STUDENT, Role.TEACHER, Role.ADMIN);
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new EntityNotFoundException("Attempt #" + attemptId + " was not found."));
        if (actor.getRole() == Role.STUDENT && !attempt.getStudentId().equals(actor.getId())) {
            throw new AuthorizationException("You can only view your own quiz results.");
        }
        return attempt;
    }
}
