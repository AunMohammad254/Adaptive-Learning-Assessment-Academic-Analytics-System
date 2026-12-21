package com.adaptivelearning.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Marking rubric composed of ordered RubricCriterion entries (BR-03, UC-09).
 */
public class Rubric {
    private final List<RubricCriterion> criteria = new ArrayList<>();

    public Rubric() {}

    public Rubric(List<RubricCriterion> criteria) {
        if (criteria != null) {
            this.criteria.addAll(criteria);
        }
    }

    public List<RubricCriterion> getCriteria() {
        return Collections.unmodifiableList(criteria);
    }

    public void setCriteria(List<RubricCriterion> newCriteria) {
        this.criteria.clear();
        if (newCriteria != null) {
            this.criteria.addAll(newCriteria);
        }
    }

    public void addCriterion(RubricCriterion criterion) {
        if (criterion != null) {
            this.criteria.add(criterion);
        }
    }

    public double getTotalMaxMarks() {
        double sum = 0.0;
        for (RubricCriterion c : criteria) {
            sum += c.getMaxMarks();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public boolean isEmpty() {
        return criteria.isEmpty();
    }
}
