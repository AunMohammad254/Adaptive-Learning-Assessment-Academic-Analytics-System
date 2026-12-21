package com.adaptivelearning.model;

import com.adaptivelearning.model.question.Question;

import java.util.Collections;
import java.util.List;

/**
 * Adaptive recommendation for a weak topic (< 50%) with up to 3 practice questions (FR-15).
 */
public class WeakTopicRecommendation {
    private final String topic;
    private final double averagePercentage;
    private final List<Question> practiceQuestions;

    public WeakTopicRecommendation(String topic, double averagePercentage, List<Question> practiceQuestions) {
        this.topic = topic;
        this.averagePercentage = Math.round(averagePercentage * 100.0) / 100.0;
        this.practiceQuestions = practiceQuestions != null
                ? Collections.unmodifiableList(practiceQuestions)
                : Collections.emptyList();
    }

    public String getTopic() { return topic; }
    public double getAveragePercentage() { return averagePercentage; }
    public List<Question> getPracticeQuestions() { return practiceQuestions; }
}
