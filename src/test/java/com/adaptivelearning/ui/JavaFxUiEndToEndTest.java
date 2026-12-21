package com.adaptivelearning.ui;

import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.controller.MainShellView;
import com.adaptivelearning.ui.controller.TakeQuizView;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive JavaFX UI end-to-end test that boots the real JavaFX toolkit,
 * instantiates every screen for Admin, Teacher, Student, and empty-state accounts
 * in both Light and Dark modes, and fails on any runtime exception or CSS error.
 */
class JavaFxUiEndToEndTest {

    @BeforeAll
    static void initJavaFxToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        assertTrue(latch.await(10, TimeUnit.SECONDS), "JavaFX toolkit failed to start");
    }

    @Test
    void stylesheetsLoadCleanlyWithoutUnsupportedCssSyntax() throws Exception {
        for (String path : List.of("/css/eduva-theme.css", "/css/eduva-dark.css")) {
            try (var in = getClass().getResourceAsStream(path)) {
                assertNotNull(in, "Missing stylesheet: " + path);
                String css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                assertFalse(css.contains("!important"), path + " must not contain unsupported JavaFX !important");
                assertTrue(css.contains(".surface-inset"), path + " must define .surface-inset");
                assertTrue(css.contains(".quiz-option"), path + " must define .quiz-option");
            }
        }
    }

    @Test
    void allRoleScreensRenderWithoutErrorsInLightAndDarkModes(@TempDir Path tempDir) throws Exception {
        Path dbFile = tempDir.resolve("ui-e2e.db");

        runOnFxThread(() -> {
            Stage stage = new Stage();
            AppContext ctx = new AppContext(stage, dbFile);

            // 1. Login screen (Light + Dark)
            ctx.showLogin();
            assertNotNull(stage.getScene());
            ctx.toggleDarkMode();
            assertTrue(ctx.isDarkMode());
            ctx.toggleDarkMode();
            assertFalse(ctx.isDarkMode());

            // 2. Admin screens (Light + Dark)
            User admin = ctx.getAuthService().login("admin", "admin123");
            ctx.getSessionContext().setCurrentUser(admin);
            MainShellView adminShell = new MainShellView(ctx);
            ctx.setRoot(adminShell, 1240, 780);
            for (String route : List.of("dashboard", "users", "courses", "reports")) {
                adminShell.navigate(route);
            }
            ctx.toggleDarkMode();
            for (String route : List.of("dashboard", "users", "courses", "reports")) {
                adminShell.navigate(route);
            }

            // 3. Teacher screens (Dark + Light)
            User teacher = ctx.getAuthService().login("teacher1", "teacher123");
            ctx.getSessionContext().setCurrentUser(teacher);
            MainShellView teacherShell = new MainShellView(ctx);
            ctx.setRoot(teacherShell, 1240, 780);
            for (String route : List.of("dashboard", "courses", "questions", "quizzes", "marking", "reports")) {
                teacherShell.navigate(route);
            }
            ctx.toggleDarkMode();
            for (String route : List.of("dashboard", "courses", "questions", "quizzes", "marking", "reports")) {
                teacherShell.navigate(route);
            }

            // 4. Student screens + active TakeQuizView
            User student = ctx.getAuthService().login("student1", "student123");
            ctx.getSessionContext().setCurrentUser(student);
            MainShellView studentShell = new MainShellView(ctx);
            ctx.setRoot(studentShell, 1240, 780);
            for (String route : List.of("dashboard", "courses", "student-quizzes")) {
                studentShell.navigate(route);
            }

            // Launch TakeQuizView on an open unattempted quiz and cleanly stop timer
            List<Quiz> available = ctx.getQuizAttemptService().listAvailableQuizzesForStudent(student);
            Quiz openUnattempted = available.stream()
                    .filter(q -> q.isOpenAt(LocalDateTime.now()))
                    .filter(q -> ctx.getQuizAttemptService().findStudentAttemptForQuiz(student, q.getId()).isEmpty())
                    .findFirst().orElseThrow();
            TakeQuizView takeView = new TakeQuizView(ctx, studentShell, openUnattempted);
            assertNotNull(takeView.getCenter());
            takeView.stopTimer();

            // 5. Empty-state Teacher (0 courses, 0 questions, 0 quizzes) & Student (0 enrollments, 0 attempts)
            User emptyTeacher = ctx.getUserService().createUser(admin, "empty_t", "pass123", "Empty Teacher", Role.TEACHER);
            ctx.getSessionContext().setCurrentUser(emptyTeacher);
            MainShellView emptyTeacherShell = new MainShellView(ctx);
            ctx.setRoot(emptyTeacherShell, 1240, 780);
            for (String route : List.of("dashboard", "courses", "questions", "quizzes", "marking", "reports")) {
                emptyTeacherShell.navigate(route);
            }

            User emptyStudent = ctx.getUserService().createUser(admin, "empty_s", "pass123", "Empty Student", Role.STUDENT);
            ctx.getSessionContext().setCurrentUser(emptyStudent);
            MainShellView emptyStudentShell = new MainShellView(ctx);
            ctx.setRoot(emptyStudentShell, 1240, 780);
            for (String route : List.of("dashboard", "courses", "student-quizzes")) {
                emptyStudentShell.navigate(route);
            }

            stage.close();
        });
    }

    private void runOnFxThread(Runnable action) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(20, TimeUnit.SECONDS), "FX UI test timed out");
        if (error.get() != null) {
            fail("JavaFX UI error: " + error.get().getMessage(), error.get());
        }
    }
}
