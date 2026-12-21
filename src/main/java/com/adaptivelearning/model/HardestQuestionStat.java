package com.adaptivelearning.model;

public class HardestQuestionStat {
    private final Long questionId;
    private final String questionText;
    private final String topic;
    private final QuestionType type;
    private final int wrongCount;
    private final int totalAnswers;

    public HardestQuestionStat(Long questionId, String questionText, String topic,
                               QuestionType type, int wrongCount, int totalAnswers) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.topic = topic;
        this.type = type;
        this.wrongCount = wrongCount;
        this.totalAnswers = totalAnswers;
    }

    public Long getQuestionId() { return questionId; }
    public String getQuestionText() { return questionText; }
    public String getTopic() { return topic; }
    public QuestionType getType() { return type; }
    public int getWrongCount() { return wrongCount; }
    public int getTotalAnswers() { return totalAnswers; }

    public double getWrongRatePercentage() {
        if (totalAnswers <= 0) return 0.0;
        return Math.round(((double) wrongCount / totalAnswers) * 10000.0) / 100.0;
    }
}
