package com.adaptivelearning.model;

/**
 * Polymorphic grading contract implemented by all Question types (UC-08, FR-12).
 */
public interface Gradable {
    double grade(String studentAnswer);
    boolean isAutoGradable();
    double getMaxMarks();
}
