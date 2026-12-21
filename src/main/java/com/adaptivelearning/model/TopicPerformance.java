package com.adaptivelearning.model;

public class TopicPerformance {
    private final String topic;
    private final double earnedMarks;
    private final double maxMarks;
    private final double averagePercentage;

    public TopicPerformance(String topic, double earnedMarks, double maxMarks) {
        this.topic = topic;
        this.earnedMarks = Math.round(earnedMarks * 100.0) / 100.0;
        this.maxMarks = Math.round(maxMarks * 100.0) / 100.0;
        this.averagePercentage = maxMarks > 0.0
                ? Math.round((earnedMarks / maxMarks) * 10000.0) / 100.0
                : 0.0;
    }

    public String getTopic() { return topic; }
    public double getEarnedMarks() { return earnedMarks; }
    public double getMaxMarks() { return maxMarks; }
    public double getAveragePercentage() { return averagePercentage; }
    public boolean isWeak() { return averagePercentage < 50.0; }
}
