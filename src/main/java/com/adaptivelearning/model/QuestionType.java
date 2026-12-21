package com.adaptivelearning.model;

public enum QuestionType {
    MCQ("MCQ"),
    TRUE_FALSE("True/False"),
    SHORT_ANSWER("Short Answer");

    private final String displayName;

    QuestionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
