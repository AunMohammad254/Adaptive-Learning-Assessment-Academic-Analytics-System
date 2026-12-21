package com.adaptivelearning.ui;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import com.adaptivelearning.model.User;
import com.adaptivelearning.repository.*;
import com.adaptivelearning.service.*;
import com.adaptivelearning.util.SessionContext;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Path;

/**
 * Central application wiring for services, repositories, session state, and JavaFX navigation.
 * Keeps UI controllers completely free of SQL (NFR-04).
 */
public class AppContext {
    private static final String LIGHT_CSS = "/css/eduva-theme.css";
    private static final String DARK_CSS = "/css/eduva-dark.css";
    private boolean darkMode = false;

    private final Stage primaryStage;
    private final DatabaseManager databaseManager;
    private final DemoDataSeeder demoDataSeeder;
    private final SessionContext sessionContext = new SessionContext();

    private final AuthService authService;
    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final QuestionBankService questionBankService;
    private final QuizService quizService;
    private final QuizAttemptService quizAttemptService;
    private final RubricMarkingService rubricMarkingService;
    private final AnalyticsService analyticsService;
    private final ActivityLogService activityLogService;

    public AppContext(Stage primaryStage, Path dbPath) {
        this.primaryStage = primaryStage;
        if (primaryStage != null && primaryStage.getIcons().isEmpty()) {
            primaryStage.getIcons().add(AppLogo.createWindowIcon(64));
        }

        this.databaseManager = dbPath != null ? new DatabaseManager(dbPath) : new DatabaseManager();
        this.databaseManager.initializeSchema();

        UserRepository userRepo = new UserRepository(databaseManager);
        CourseRepository courseRepo = new CourseRepository(databaseManager);
        EnrollmentRepository enrollmentRepo = new EnrollmentRepository(databaseManager);
        QuestionRepository questionRepo = new QuestionRepository(databaseManager);
        QuizRepository quizRepo = new QuizRepository(databaseManager, questionRepo);
        AttemptRepository attemptRepo = new AttemptRepository(databaseManager);
        AnswerRepository answerRepo = new AnswerRepository(databaseManager, questionRepo);
        ActivityLogRepository logRepo = new ActivityLogRepository(databaseManager);

        this.demoDataSeeder = new DemoDataSeeder(userRepo, courseRepo, enrollmentRepo, questionRepo,
                quizRepo, attemptRepo, answerRepo, logRepo);
        this.demoDataSeeder.seedIfEmpty();

        this.activityLogService = new ActivityLogService(logRepo);
        this.authService = new AuthService(userRepo, activityLogService);
        this.userService = new UserService(userRepo, activityLogService);
        this.courseService = new CourseService(courseRepo, activityLogService);
        this.enrollmentService = new EnrollmentService(enrollmentRepo, userRepo, courseRepo, activityLogService);
        this.questionBankService = new QuestionBankService(questionRepo, courseService, activityLogService);
        this.quizService = new QuizService(quizRepo, courseService, activityLogService);
        this.quizAttemptService = new QuizAttemptService(quizRepo, courseRepo, enrollmentRepo, attemptRepo, answerRepo, activityLogService);
        this.rubricMarkingService = new RubricMarkingService(answerRepo, attemptRepo, quizRepo, courseService, activityLogService);
        this.analyticsService = new AnalyticsService(attemptRepo, questionRepo, quizRepo, courseRepo, courseService);
    }

    public void setRoot(Parent root, double width, double height) {
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root, width, height);
            applyTheme(scene);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
            applyTheme(scene);
        }
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void toggleDarkMode() {
        darkMode = !darkMode;
        Scene scene = primaryStage.getScene();
        if (scene != null) {
            applyTheme(scene);
            if (scene.getRoot() != null) {
                UiAnimations.fadeSlideIn(scene.getRoot(), 4, 180);
            }
        }
    }

    private void applyTheme(Scene scene) {
        // AtlantaFX Primer Light / Dark base stylesheet for polished native controls & dialogs
        Application.setUserAgentStylesheet(darkMode
                ? new PrimerDark().getUserAgentStylesheet()
                : new PrimerLight().getUserAgentStylesheet());
        String css = getClass().getResource(darkMode ? DARK_CSS : LIGHT_CSS).toExternalForm();
        scene.getStylesheets().setAll(css);
    }

    public void showLogin() {
        sessionContext.clear();
        primaryStage.setTitle("AdaptiveLearn · Adaptive Learning System — Sign In");
        setRoot(new com.adaptivelearning.ui.controller.LoginView(this), 1180, 740);
    }

    public void showMainShell() {
        User user = sessionContext.getCurrentUser();
        primaryStage.setTitle("AdaptiveLearn · Adaptive Learning System (" + user.getRole() + ")");
        setRoot(new com.adaptivelearning.ui.controller.MainShellView(this), 1240, 780);
    }

    public void resetDemoData() {
        RoleGuard.requireRole(getCurrentUser(), com.adaptivelearning.model.Role.ADMIN);
        databaseManager.clearAllData();
        demoDataSeeder.seedIfEmpty();
        User freshAdmin = authService.login("admin", "admin123");
        sessionContext.setCurrentUser(freshAdmin);
        activityLogService.record(freshAdmin, "RESET_DEMO", "Administrator reset database to fresh demo dataset");
    }

    public Stage getPrimaryStage() { return primaryStage; }
    public SessionContext getSessionContext() { return sessionContext; }
    public User getCurrentUser() { return sessionContext.getCurrentUser(); }

    public AuthService getAuthService() { return authService; }
    public UserService getUserService() { return userService; }
    public CourseService getCourseService() { return courseService; }
    public EnrollmentService getEnrollmentService() { return enrollmentService; }
    public QuestionBankService getQuestionBankService() { return questionBankService; }
    public QuizService getQuizService() { return quizService; }
    public QuizAttemptService getQuizAttemptService() { return quizAttemptService; }
    public RubricMarkingService getRubricMarkingService() { return rubricMarkingService; }
    public AnalyticsService getAnalyticsService() { return analyticsService; }
    public ActivityLogService getActivityLogService() { return activityLogService; }
}
