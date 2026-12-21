package com.adaptivelearning.model.question;

import com.adaptivelearning.model.Difficulty;
import com.adaptivelearning.model.QuestionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Multiple-Choice Question with 2 to 6 options and exactly one correct option (BR-01).
 */
public class MCQQuestion extends Question {
    private final List<String> options = new ArrayList<>();
    private int correctOptionIndex = -1;

    public MCQQuestion() {}

    public MCQQuestion(Long id, Long courseId, String text, String topic, Difficulty difficulty,
                       double marks, List<String> options, int correctOptionIndex) {
        super(id, courseId, text, topic, difficulty, marks);
        if (options != null) {
            this.options.addAll(options);
        }
        this.correctOptionIndex = correctOptionIndex;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MCQ;
    }

    @Override
    public boolean isAutoGradable() {
        return true;
    }

    @Override
    public double grade(String studentAnswer) {
        if (studentAnswer == null || studentAnswer.isBlank()) {
            return 0.0;
        }
        if (correctOptionIndex < 0 || correctOptionIndex >= options.size()) {
            return 0.0;
        }
        String trimmed = studentAnswer.trim();
        // Match either by 0-based index or by exact option text
        try {
            int chosenIndex = Integer.parseInt(trimmed);
            return chosenIndex == correctOptionIndex ? marks : 0.0;
        } catch (NumberFormatException ignored) {
            String correctText = options.get(correctOptionIndex);
            return correctText != null && correctText.trim().equalsIgnoreCase(trimmed) ? marks : 0.0;
        }
    }

    @Override
    public String getCorrectAnswerSummary() {
        if (correctOptionIndex >= 0 && correctOptionIndex < options.size()) {
            return options.get(correctOptionIndex);
        }
        return "";
    }

    @Override
    public Question copyAsNew() {
        return new MCQQuestion(null, courseId, text, topic, difficulty, marks, new ArrayList<>(options), correctOptionIndex);
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public void setOptions(List<String> newOptions) {
        this.options.clear();
        if (newOptions != null) {
            this.options.addAll(newOptions);
        }
    }

    public int getCorrectOptionIndex() { return correctOptionIndex; }
    public void setCorrectOptionIndex(int correctOptionIndex) { this.correctOptionIndex = correctOptionIndex; }
}
