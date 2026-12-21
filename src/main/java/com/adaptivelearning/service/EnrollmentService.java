package com.adaptivelearning.service;

import com.adaptivelearning.exception.BusinessRuleException;
import com.adaptivelearning.exception.DuplicateEnrollmentException;
import com.adaptivelearning.exception.EntityNotFoundException;
import com.adaptivelearning.model.Course;
import com.adaptivelearning.model.Enrollment;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.CourseRepository;
import com.adaptivelearning.repository.EnrollmentRepository;
import com.adaptivelearning.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Admin enrollment management enforcing BR-10 (no duplicate enrollment) and NFR-05 (UC-04, FR-04).
 */
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ActivityLogService activityLogService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, UserRepository userRepository,
                             CourseRepository courseRepository, ActivityLogService activityLogService) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.activityLogService = activityLogService;
    }

    public Enrollment enrollStudent(User actor, Long studentId, Long courseId) {
        RoleGuard.requireRole(actor, Role.ADMIN);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student #" + studentId + " was not found."));
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessRuleException("BR-ENROLL", "Only accounts with role STUDENT can be enrolled.");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course #" + courseId + " was not found."));

        if (enrollmentRepository.existsByStudentAndCourse(studentId, courseId)) {
            throw new DuplicateEnrollmentException(
                    student.getFullName() + " is already enrolled in " + course.getCode() + ".");
        }

        Enrollment saved = enrollmentRepository.save(new Enrollment(null, studentId, courseId, LocalDateTime.now()));
        saved.setStudentName(student.getFullName());
        saved.setStudentUsername(student.getUsername());
        saved.setCourseCode(course.getCode());
        saved.setCourseTitle(course.getTitle());

        activityLogService.record(actor, "ENROLL_STUDENT",
                "Enrolled " + student.getUsername() + " in " + course.getCode());
        return saved;
    }

    public void removeEnrollment(User actor, Long studentId, Long courseId) {
        RoleGuard.requireRole(actor, Role.ADMIN);
        if (!enrollmentRepository.existsByStudentAndCourse(studentId, courseId)) {
            throw new EntityNotFoundException("Enrollment not found for student #" + studentId + " in course #" + courseId + ".");
        }
        enrollmentRepository.deleteByStudentAndCourse(studentId, courseId);
        activityLogService.record(actor, "REMOVE_ENROLLMENT",
                "Removed student #" + studentId + " from course #" + courseId);
    }

    public List<Enrollment> listByCourse(User actor, Long courseId) {
        RoleGuard.requireRole(actor, Role.ADMIN, Role.TEACHER);
        return enrollmentRepository.findByCourseId(courseId);
    }

    public List<Enrollment> listByStudent(User actor, Long studentId) {
        RoleGuard.requireRole(actor, Role.ADMIN, Role.STUDENT);
        return enrollmentRepository.findByStudentId(studentId);
    }
}
