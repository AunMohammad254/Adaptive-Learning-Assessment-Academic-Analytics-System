package com.adaptivelearning.model;

import java.util.Collections;
import java.util.List;

/**
 * Student progress summary for UC-10 / FR-15.
 */
public class StudentProgressReport {
    private final Long studentId;
    private final List<Attempt> pastAttempts;
    private final List<TopicPerformance> topicPerformances;
    private final List<WeakTopicRecommendation> weakTopics;
    private final double overallAveragePercentage;

    public StudentProgressReport(Long studentId, List<Attempt> pastAttempts,
                                 List<TopicPerformance> topicPerformances,
                                 List<WeakTopicRecommendation> weakTopics,
                                 double overallAveragePercentage) {
        this.studentId = studentId;
        this.pastAttempts = pastAttempts != null ? Collections.unmodifiableList(pastAttempts) : Collections.emptyList();
        this.topicPerformances = topicPerformances != null ? Collections.unmodifiableList(topicPerformances) : Collections.emptyList();
        this.weakTopics = weakTopics != null ? Collections.unmodifiableList(weakTopics) : Collections.emptyList();
        this.overallAveragePercentage = Math.round(overallAveragePercentage * 100.0) / 100.0;
    }

    public Long getStudentId() { return studentId; }
    public List<Attempt> getPastAttempts() { return pastAttempts; }
    public List<TopicPerformance> getTopicPerformances() { return topicPerformances; }
    public List<WeakTopicRecommendation> getWeakTopics() { return weakTopics; }
    public double getOverallAveragePercentage() { return overallAveragePercentage; }
}
