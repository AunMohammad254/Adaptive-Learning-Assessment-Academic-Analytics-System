package com.adaptivelearning.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One student's single attempt at a Quiz, composed of its Answer records (FR-10..FR-14, BR-07).
 */
public class Attempt {
    private Long id;
    private Long quizId;
    private String quizTitle;
    private String courseCode;
    private Long studentId;
    private String studentName;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private AttemptStatus status = AttemptStatus.IN_PROGRESS;
    private double totalScore;
    private double maxScore;
    private final List<Answer> answers = new ArrayList<>();

    public Attempt() {}

    public Attempt(Long id, Long quizId, Long studentId, LocalDateTime startedAt,
                   LocalDateTime submittedAt, AttemptStatus status, double totalScore, double maxScore) {
        this.id = id;
        this.quizId = quizId;
        this.studentId = studentId;
        this.startedAt = startedAt;
        this.submittedAt = submittedAt;
        this.status = status != null ? status : AttemptStatus.IN_PROGRESS;
        this.totalScore = totalScore;
        this.maxScore = maxScore;
    }

    public double getPercentage() {
        if (maxScore <= 0.0) {
            return 0.0;
        }
        return Math.round((totalScore / maxScore) * 10000.0) / 100.0;
    }

    public boolean isPassed() {
        return status == AttemptStatus.GRADED && getPercentage() >= 50.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public String getQuizTitle() { return quizTitle; }
    public void setQuizTitle(String quizTitle) { this.quizTitle = quizTitle; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public AttemptStatus getStatus() { return status; }
    public void setStatus(AttemptStatus status) { this.status = status; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public double getMaxScore() { return maxScore; }
    public void setMaxScore(double maxScore) { this.maxScore = maxScore; }

    public List<Answer> getAnswers() {
        return Collections.unmodifiableList(answers);
    }

    public void setAnswers(List<Answer> newAnswers) {
        this.answers.clear();
        if (newAnswers != null) {
            this.answers.addAll(newAnswers);
        }
    }
}
