package com.adaptivelearning.model;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Per-quiz class analytics report implementing Exportable for CSV export (FR-16, FR-17).
 */
public class QuizAnalyticsReport implements Exportable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Long quizId;
    private final String quizTitle;
    private final String courseCode;
    private final double totalMarks;
    private final int gradedAttemptCount;
    private final double averageScore;
    private final double passRatePercentage;
    private final double highestScore;
    private final double lowestScore;
    private final List<HardestQuestionStat> hardestQuestions;
    private final List<Attempt> gradedAttempts;

    public QuizAnalyticsReport(Long quizId, String quizTitle, String courseCode, double totalMarks,
                               int gradedAttemptCount, double averageScore, double passRatePercentage,
                               double highestScore, double lowestScore,
                               List<HardestQuestionStat> hardestQuestions, List<Attempt> gradedAttempts) {
        this.quizId = quizId;
        this.quizTitle = quizTitle;
        this.courseCode = courseCode;
        this.totalMarks = totalMarks;
        this.gradedAttemptCount = gradedAttemptCount;
        this.averageScore = Math.round(averageScore * 100.0) / 100.0;
        this.passRatePercentage = Math.round(passRatePercentage * 100.0) / 100.0;
        this.highestScore = Math.round(highestScore * 100.0) / 100.0;
        this.lowestScore = Math.round(lowestScore * 100.0) / 100.0;
        this.hardestQuestions = hardestQuestions != null ? Collections.unmodifiableList(hardestQuestions) : Collections.emptyList();
        this.gradedAttempts = gradedAttempts != null ? Collections.unmodifiableList(gradedAttempts) : Collections.emptyList();
    }

    @Override
    public String[] getCsvHeaders() {
        return new String[]{"Course", "Quiz", "Student", "Score", "Max Score", "Percentage", "Result", "Submitted At"};
    }

    @Override
    public List<String[]> toCsvRows() {
        List<String[]> rows = new ArrayList<>();
        for (Attempt a : gradedAttempts) {
            rows.add(new String[]{
                    courseCode != null ? courseCode : "",
                    quizTitle != null ? quizTitle : "",
                    a.getStudentName() != null ? a.getStudentName() : ("Student #" + a.getStudentId()),
                    String.format("%.2f", a.getTotalScore()),
                    String.format("%.2f", a.getMaxScore()),
                    String.format("%.2f%%", a.getPercentage()),
                    a.isPassed() ? "PASS" : "FAIL",
                    a.getSubmittedAt() != null ? a.getSubmittedAt().format(FMT) : ""
            });
        }
        return rows;
    }

    public Long getQuizId() { return quizId; }
    public String getQuizTitle() { return quizTitle; }
    public String getCourseCode() { return courseCode; }
    public double getTotalMarks() { return totalMarks; }
    public int getGradedAttemptCount() { return gradedAttemptCount; }
    public double getAverageScore() { return averageScore; }
    public double getPassRatePercentage() { return passRatePercentage; }
    public double getHighestScore() { return highestScore; }
    public double getLowestScore() { return lowestScore; }
    public List<HardestQuestionStat> getHardestQuestions() { return hardestQuestions; }
    public List<Attempt> getGradedAttempts() { return gradedAttempts; }
}
