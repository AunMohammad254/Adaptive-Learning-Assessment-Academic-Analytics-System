package com.adaptivelearning.model;

public class RubricCriterion {
    private Long id;
    private String description;
    private double maxMarks;

    public RubricCriterion() {}

    public RubricCriterion(Long id, String description, double maxMarks) {
        this.id = id;
        this.description = description;
        this.maxMarks = maxMarks;
    }

    public RubricCriterion(String description, double maxMarks) {
        this(null, description, maxMarks);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }
}
