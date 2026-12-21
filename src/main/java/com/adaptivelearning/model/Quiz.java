package com.adaptivelearning.model;

import com.adaptivelearning.model.question.Question;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Timed Quiz composed of selected Question Bank entries (FR-08, FR-09, BR-04, BR-05).
 */
public class Quiz implements Timed {
    private Long id;
    private Long courseId;
    private String courseCode;
    private String title;
    private int timeLimitMinutes;
    private LocalDateTime openAt;
    private LocalDateTime closeAt;
    private QuizStatus status = QuizStatus.DRAFT;
    private final List<Question> questions = new ArrayList<>();

    public Quiz() {}

    public Quiz(Long id, Long courseId, String title, int timeLimitMinutes,
                LocalDateTime openAt, LocalDateTime closeAt, QuizStatus status) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.timeLimitMinutes = timeLimitMinutes;
        this.openAt = openAt;
        this.closeAt = closeAt;
        this.status = status != null ? status : QuizStatus.DRAFT;
    }

    public double getTotalMarks() {
        double sum = 0.0;
        for (Question q : questions) {
            sum += q.getMarks();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    @Override
    public boolean isOpenAt(LocalDateTime moment) {
        if (moment == null || openAt == null || closeAt == null) {
            return false;
        }
        return status == QuizStatus.PUBLISHED
                && !moment.isBefore(openAt)
                && !moment.isAfter(closeAt);
    }

    public QuizStatus getEffectiveStatus(LocalDateTime moment) {
        if (status == QuizStatus.DRAFT) {
            return QuizStatus.DRAFT;
        }
        if (status == QuizStatus.CLOSED || (closeAt != null && moment != null && moment.isAfter(closeAt))) {
            return QuizStatus.CLOSED;
        }
        return QuizStatus.PUBLISHED;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public void setTimeLimitMinutes(int timeLimitMinutes) { this.timeLimitMinutes = timeLimitMinutes; }

    @Override
    public LocalDateTime getOpenAt() { return openAt; }
    public void setOpenAt(LocalDateTime openAt) { this.openAt = openAt; }

    @Override
    public LocalDateTime getCloseAt() { return closeAt; }
    public void setCloseAt(LocalDateTime closeAt) { this.closeAt = closeAt; }

    public QuizStatus getStatus() { return status; }
    public void setStatus(QuizStatus status) { this.status = status; }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }

    public void setQuestions(List<Question> newQuestions) {
        this.questions.clear();
        if (newQuestions != null) {
            this.questions.addAll(newQuestions);
        }
    }

    @Override
    public String toString() {
        return (courseCode != null ? courseCode + " · " : "") + title;
    }
}
