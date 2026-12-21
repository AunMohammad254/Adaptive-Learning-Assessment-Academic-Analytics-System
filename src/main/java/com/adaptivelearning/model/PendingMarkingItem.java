package com.adaptivelearning.model;

import com.adaptivelearning.model.question.ShortAnswerQuestion;

/**
 * View model combining a student's pending short answer with its question, quiz, and student info (FR-13).
 */
public class PendingMarkingItem {
    private final Answer answer;
    private final ShortAnswerQuestion question;
    private final Long quizId;
    private final String quizTitle;
    private final String courseCode;
    private final Long studentId;
    private final String studentName;

    public PendingMarkingItem(Answer answer, ShortAnswerQuestion question, Long quizId,
                              String quizTitle, String courseCode, Long studentId, String studentName) {
        this.answer = answer;
        this.question = question;
        this.quizId = quizId;
        this.quizTitle = quizTitle;
        this.courseCode = courseCode;
        this.studentId = studentId;
        this.studentName = studentName;
    }

    public Answer getAnswer() { return answer; }
    public ShortAnswerQuestion getQuestion() { return question; }
    public Long getQuizId() { return quizId; }
    public String getQuizTitle() { return quizTitle; }
    public String getCourseCode() { return courseCode; }
    public Long getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
}
