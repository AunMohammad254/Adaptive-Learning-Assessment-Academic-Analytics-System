package com.adaptivelearning.model.question;

import com.adaptivelearning.model.Difficulty;
import com.adaptivelearning.model.QuestionType;
import com.adaptivelearning.model.Rubric;
import com.adaptivelearning.model.RubricCriterion;

import java.util.ArrayList;
import java.util.List;

/**
 * Written Short Answer Question graded manually by a teacher using its Rubric (BR-03, UC-09).
 */
public class ShortAnswerQuestion extends Question {
    private Rubric rubric = new Rubric();

    public ShortAnswerQuestion() {}

    public ShortAnswerQuestion(Long id, Long courseId, String text, String topic, Difficulty difficulty,
                               double marks, Rubric rubric) {
        super(id, courseId, text, topic, difficulty, marks);
        this.rubric = rubric != null ? rubric : new Rubric();
    }

    @Override
    public QuestionType getType() {
        return QuestionType.SHORT_ANSWER;
    }

    @Override
    public boolean isAutoGradable() {
        return false;
    }

    @Override
    public double grade(String studentAnswer) {
        // Short answers are marked "Waiting for teacher" (FR-12) and graded via RubricMarkingService.
        return 0.0;
    }

    @Override
    public String getCorrectAnswerSummary() {
        if (rubric == null || rubric.isEmpty()) {
            return "Teacher rubric marking";
        }
        StringBuilder sb = new StringBuilder();
        for (RubricCriterion c : rubric.getCriteria()) {
            if (!sb.isEmpty()) sb.append(" | ");
            sb.append(c.getDescription()).append(" (").append(c.getMaxMarks()).append(" pts)");
        }
        return sb.toString();
    }

    @Override
    public Question copyAsNew() {
        List<RubricCriterion> copiedCriteria = new ArrayList<>();
        if (rubric != null) {
            for (RubricCriterion c : rubric.getCriteria()) {
                copiedCriteria.add(new RubricCriterion(null, c.getDescription(), c.getMaxMarks()));
            }
        }
        return new ShortAnswerQuestion(null, courseId, text, topic, difficulty, marks, new Rubric(copiedCriteria));
    }

    public Rubric getRubric() { return rubric; }
    public void setRubric(Rubric rubric) { this.rubric = rubric != null ? rubric : new Rubric(); }
}
