package com.adaptivelearning.service;

import com.adaptivelearning.exception.AuthorizationException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Course;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.CourseRepository;
import com.adaptivelearning.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages courses with teacher ownership and archive visibility rules (UC-03, FR-03, NFR-05).
 */
public class CourseService {
    private final CourseRepository courseRepository;
    private final ActivityLogService activityLogService;

    public CourseService(CourseRepository courseRepository, ActivityLogService activityLogService) {
        this.courseRepository = courseRepository;
        this.activityLogService = activityLogService;
    }

    public List<Course> getVisibleCourses(User actor) {
        RoleGuard.requireRole(actor, Role.ADMIN, Role.TEACHER, Role.STUDENT);
        return switch (actor.getRole()) {
            case ADMIN -> courseRepository.findAll();
            case TEACHER -> courseRepository.findByTeacherId(actor.getId());
            case STUDENT -> courseRepository.findActiveEnrolledByStudentId(actor.getId());
        };
    }

    public Course createCourse(User actor, String code, String title, String description) {
        RoleGuard.requireRole(actor, Role.TEACHER);

        Map<String, String> errors = validateCourseFields(code, title);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String cleanCode = code.trim().toUpperCase();
        if (courseRepository.findByCode(cleanCode).isPresent()) {
            throw new ValidationException("code", "Course code '" + cleanCode + "' already exists.");
        }

        Course saved = courseRepository.save(new Course(
                null, cleanCode, title.trim(), ValidationUtil.trimOrEmpty(description), actor.getId(), false));
        saved.setTeacherName(actor.getFullName());
        activityLogService.record(actor, "CREATE_COURSE", "Created course " + cleanCode + " - " + saved.getTitle());
        return saved;
    }

    public Course updateCourse(User actor, Long courseId, String code, String title, String description) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Course existing = getCourseOrThrow(courseId);
        verifyTeacherOwnsCourse(actor, existing);

        Map<String, String> errors = validateCourseFields(code, title);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String cleanCode = code.trim().toUpperCase();
        courseRepository.findByCode(cleanCode).ifPresent(other -> {
            if (!other.getId().equals(existing.getId())) {
                throw new ValidationException("code", "Course code '" + cleanCode + "' already exists.");
            }
        });

        existing.setCode(cleanCode);
        existing.setTitle(title.trim());
        existing.setDescription(ValidationUtil.trimOrEmpty(description));
        Course saved = courseRepository.save(existing);
        activityLogService.record(actor, "UPDATE_COURSE", "Updated course " + cleanCode);
        return saved;
    }

    public Course setCourseArchived(User actor, Long courseId, boolean archived) {
        RoleGuard.requireRole(actor, Role.TEACHER);
        Course existing = getCourseOrThrow(courseId);
        verifyTeacherOwnsCourse(actor, existing);

        existing.setArchived(archived);
        Course saved = courseRepository.save(existing);
        activityLogService.record(actor, archived ? "ARCHIVE_COURSE" : "UNARCHIVE_COURSE",
                (archived ? "Archived" : "Restored") + " course " + saved.getCode());
        return saved;
    }

    public Course getCourseOrThrow(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course #" + courseId + " was not found."));
    }

    public void verifyTeacherOwnsCourse(User teacher, Course course) {
        if (!course.getTeacherId().equals(teacher.getId())) {
            throw new AuthorizationException("You can only manage your own courses.");
        }
    }

    private Map<String, String> validateCourseFields(String code, String title) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(code)) {
            errors.put("code", "Course code is required.");
        }
        if (ValidationUtil.isBlank(title)) {
            errors.put("title", "Course title is required.");
        }
        return errors;
    }
}
