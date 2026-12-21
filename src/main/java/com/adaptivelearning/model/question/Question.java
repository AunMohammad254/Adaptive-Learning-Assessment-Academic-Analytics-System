package com.adaptivelearning.model.question;

import com.adaptivelearning.model.Difficulty;
import com.adaptivelearning.model.Gradable;
import com.adaptivelearning.model.QuestionType;

/**
 * Abstract superclass for all question types in the Question Bank (FR-05).
 * Concrete subclasses provide polymorphic grading behavior via Gradable.
 */
public abstract class Question implements Gradable {
    protected Long id;
    protected Long courseId;
    protected String text;
    protected String topic;
    protected Difficulty difficulty;
    protected double marks;
    protected boolean archived;

    protected Question() {}

    protected Question(Long id, Long courseId, String text, String topic, Difficulty difficulty, double marks) {
        this.id = id;
        this.courseId = courseId;
        this.text = text;
        this.topic = topic;
        this.difficulty = difficulty;
        this.marks = marks;
    }

    public abstract QuestionType getType();

    public abstract String getCorrectAnswerSummary();

    public abstract Question copyAsNew();

    @Override
    public double getMaxMarks() {
        return marks;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
}
