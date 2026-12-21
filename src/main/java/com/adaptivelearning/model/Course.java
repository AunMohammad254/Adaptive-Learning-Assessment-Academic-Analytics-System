package com.adaptivelearning.model;

public class Course {
    private Long id;
    private String code;
    private String title;
    private String description;
    private Long teacherId;
    private String teacherName;
    private boolean archived;

    public Course() {}

    public Course(Long id, String code, String title, String description, Long teacherId, boolean archived) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.description = description;
        this.teacherId = teacherId;
        this.archived = archived;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    @Override
    public String toString() {
        return code + " — " + title;
    }
}
