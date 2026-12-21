package com.adaptivelearning.service;

import com.adaptivelearning.exception.*;
import com.adaptivelearning.model.Course;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.*;
import com.adaptivelearning.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoreServicesTest {

    @TempDir
    Path tempDir;

    private AuthService authService;
    private UserService userService;
    private CourseService courseService;
    private EnrollmentService enrollmentService;
    private ActivityLogService activityLogService;

    private User admin;
    private User teacher1;
    private User teacher2;
    private User student1;

    @BeforeEach
    void setUp() {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("core-services.db"));
        db.initializeSchema();

        UserRepository userRepo = new UserRepository(db);
        CourseRepository courseRepo = new CourseRepository(db);
        EnrollmentRepository enrollmentRepo = new EnrollmentRepository(db);
        ActivityLogRepository logRepo = new ActivityLogRepository(db);

        activityLogService = new ActivityLogService(logRepo);
        authService = new AuthService(userRepo, activityLogService);
        userService = new UserService(userRepo, activityLogService);
        courseService = new CourseService(courseRepo, activityLogService);
        enrollmentService = new EnrollmentService(enrollmentRepo, userRepo, courseRepo, activityLogService);

        admin = userRepo.save(new User(null, "admin", PasswordHasher.hash("admin123"), "Admin User", Role.ADMIN, true));
        teacher1 = userRepo.save(new User(null, "t1", PasswordHasher.hash("pass123"), "Teacher One", Role.TEACHER, true));
        teacher2 = userRepo.save(new User(null, "t2", PasswordHasher.hash("pass123"), "Teacher Two", Role.TEACHER, true));
        student1 = userRepo.save(new User(null, "s1", PasswordHasher.hash("pass123"), "Student One", Role.STUDENT, true));
    }

    @Test
    void loginSucceedsForActiveUserAndRejectsWrongPasswordOrDeactivated() {
        User loggedIn = authService.login("s1", "pass123");
        assertEquals(Role.STUDENT, loggedIn.getRole());

        assertThrows(AuthenticationException.class, () -> authService.login("s1", "wrong"));
        assertThrows(ValidationException.class, () -> authService.login("", "pass123"));

        // FR-02: Deactivated user cannot log in
        userService.setUserActive(admin, student1.getId(), false);
        assertThrows(AuthenticationException.class, () -> authService.login("s1", "pass123"));
    }

    @Test
    void roleChecksAreEnforcedInServiceLayerNfr05() {
        // Student cannot create users or courses or enroll
        assertThrows(AuthorizationException.class, () -> userService.createUser(student1, "x", "1234", "X", Role.STUDENT));
        assertThrows(AuthorizationException.class, () -> courseService.createCourse(student1, "CS999", "Hack", ""));
        assertThrows(AuthorizationException.class, () -> courseService.createCourse(admin, "CS999", "AdminCourse", ""));

        Course c1 = courseService.createCourse(teacher1, "CS201", "OOP", "Java OOP");
        // Teacher 2 cannot edit or archive Teacher 1's course
        assertThrows(AuthorizationException.class, () -> courseService.setCourseArchived(teacher2, c1.getId(), true));
        // Teacher cannot enroll students (Admin only)
        assertThrows(AuthorizationException.class, () -> enrollmentService.enrollStudent(teacher1, student1.getId(), c1.getId()));
    }

    @Test
    void archivedCoursesAreHiddenFromEnrolledStudentsFr03() {
        Course c1 = courseService.createCourse(teacher1, "CS201", "OOP", "Java OOP");
        enrollmentService.enrollStudent(admin, student1.getId(), c1.getId());

        assertEquals(1, courseService.getVisibleCourses(student1).size());

        courseService.setCourseArchived(teacher1, c1.getId(), true);
        assertTrue(courseService.getVisibleCourses(student1).isEmpty(), "Archived courses must be hidden from students");
        assertEquals(1, courseService.getVisibleCourses(teacher1).size(), "Teacher still sees own archived course");
    }

    @Test
    void duplicateEnrollmentThrowsBr10AndRemovalWorks() {
        Course c1 = courseService.createCourse(teacher1, "CS201", "OOP", "Java OOP");
        enrollmentService.enrollStudent(admin, student1.getId(), c1.getId());

        assertThrows(DuplicateEnrollmentException.class,
                () -> enrollmentService.enrollStudent(admin, student1.getId(), c1.getId()));

        enrollmentService.removeEnrollment(admin, student1.getId(), c1.getId());
        assertTrue(enrollmentService.listByCourse(admin, c1.getId()).isEmpty());
    }

    @Test
    void activityLogsRecordAndExportToCsvFr20() throws Exception {
        authService.login("admin", "admin123");
        List<?> logs = activityLogService.getRecentLogs(admin, 10);
        assertFalse(logs.isEmpty());

        Path csv = tempDir.resolve("activity-log.csv");
        activityLogService.exportLogsToCsv(admin, 50, csv);
        String content = java.nio.file.Files.readString(csv);
        assertTrue(content.contains("Timestamp,Username,Action,Details"));
        assertTrue(content.contains("LOGIN"));
    }

    @Test
    void userCanChangeOwnPasswordWithCurrentPasswordVerification() {
        assertThrows(ValidationException.class,
                () -> userService.changeOwnPassword(student1, "wrong_old", "newpass123"));
        assertThrows(ValidationException.class,
                () -> userService.changeOwnPassword(student1, "pass123", "12"));

        User updated = userService.changeOwnPassword(student1, "pass123", "newpass123");
        assertNotNull(updated);
        assertThrows(AuthenticationException.class, () -> authService.login("s1", "pass123"));
        assertEquals("s1", authService.login("s1", "newpass123").getUsername());
    }
}
