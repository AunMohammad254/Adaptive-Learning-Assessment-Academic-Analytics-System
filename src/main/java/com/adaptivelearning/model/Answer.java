package com.adaptivelearning.model;

public class Answer {
    private Long id;
    private Long attemptId;
    private Long questionId;
    private String studentAnswer;
    private Double marksAwarded;
    private double maxMarks;
    private AnswerStatus status = AnswerStatus.PENDING_AUTO;
    private String feedback;

    public Answer() {}

    public Answer(Long id, Long attemptId, Long questionId, String studentAnswer,
                  Double marksAwarded, double maxMarks, AnswerStatus status, String feedback) {
        this.id = id;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.studentAnswer = studentAnswer;
        this.marksAwarded = marksAwarded;
        this.maxMarks = maxMarks;
        this.status = status != null ? status : AnswerStatus.PENDING_AUTO;
        this.feedback = feedback;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getStudentAnswer() { return studentAnswer; }
    public void setStudentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; }

    public Double getMarksAwarded() { return marksAwarded; }
    public void setMarksAwarded(Double marksAwarded) { this.marksAwarded = marksAwarded; }

    public double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }

    public AnswerStatus getStatus() { return status; }
    public void setStatus(AnswerStatus status) { this.status = status; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
}
