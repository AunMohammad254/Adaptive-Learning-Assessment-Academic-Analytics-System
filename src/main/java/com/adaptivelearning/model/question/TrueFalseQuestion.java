package com.adaptivelearning.model.question;

import com.adaptivelearning.model.Difficulty;
import com.adaptivelearning.model.QuestionType;

/**
 * True/False Question with an explicit boolean correct answer (BR-02).
 */
public class TrueFalseQuestion extends Question {
    private Boolean correctAnswer;

    public TrueFalseQuestion() {}

    public TrueFalseQuestion(Long id, Long courseId, String text, String topic, Difficulty difficulty,
                             double marks, Boolean correctAnswer) {
        super(id, courseId, text, topic, difficulty, marks);
        this.correctAnswer = correctAnswer;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public boolean isAutoGradable() {
        return true;
    }

    @Override
    public double grade(String studentAnswer) {
        if (studentAnswer == null || studentAnswer.isBlank() || correctAnswer == null) {
            return 0.0;
        }
        String normalized = studentAnswer.trim().toLowerCase();
        if ("true".equals(normalized) || "t".equals(normalized)) {
            return Boolean.TRUE.equals(correctAnswer) ? marks : 0.0;
        }
        if ("false".equals(normalized) || "f".equals(normalized)) {
            return Boolean.FALSE.equals(correctAnswer) ? marks : 0.0;
        }
        return 0.0;
    }

    @Override
    public String getCorrectAnswerSummary() {
        return correctAnswer == null ? "" : (correctAnswer ? "True" : "False");
    }

    @Override
    public Question copyAsNew() {
        return new TrueFalseQuestion(null, courseId, text, topic, difficulty, marks, correctAnswer);
    }

    public Boolean getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(Boolean correctAnswer) { this.correctAnswer = correctAnswer; }
}
