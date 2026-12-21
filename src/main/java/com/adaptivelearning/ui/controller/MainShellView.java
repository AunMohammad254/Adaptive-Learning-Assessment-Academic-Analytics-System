package com.adaptivelearning.ui.controller;

import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.UiAnimations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Eduva-styled application shell with role-based white sidebar, icons, smooth screen transitions, and top header bar (FR-01).
 */
public class MainShellView extends BorderPane {
    private final AppContext ctx;
    private final VBox navContainer = new VBox(6);
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final Label pageTitle = new Label("Dashboard");
    private final Label pageSubtitle = new Label("");
    private final StackPane contentHost = new StackPane();

    public MainShellView(AppContext ctx) {
        this.ctx = ctx;
        setLeft(buildSidebar());
        setTop(buildTopbar());
        setCenter(contentHost);
        contentHost.setPadding(new Insets(20, 26, 22, 26));

        navigate("dashboard");
    }

    private VBox buildSidebar() {
        User user = ctx.getCurrentUser();
        VBox sidebar = new VBox(14);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(242);

        // Brand Header
        HBox brandRow = new HBox(10);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        brandRow.setPadding(new Insets(0, 0, 8, 4));
        Label icon = new Label("e");
        icon.getStyleClass().add("brand-icon");
        VBox brandTexts = new VBox(1);
        Label brandName = new Label("eduva");
        brandName.getStyleClass().add("brand-title");
        Label roleSub = new Label(user.getRole().name() + " WORKSPACE");
        roleSub.getStyleClass().add("brand-subtitle");
        brandTexts.getChildren().addAll(brandName, roleSub);
        brandRow.getChildren().addAll(icon, brandTexts);

        Label menuLabel = new Label("NAVIGATION");
        menuLabel.getStyleClass().add("nav-section-label");

        // Role-specific menu items with crisp icons (FR-01)
        Role role = user.getRole();
        addNav("dashboard", "⊞   Dashboard");
        if (role == Role.ADMIN) {
            addNav("users", "◉   User Accounts");
            addNav("courses", "▤   Courses & Enrollments");
            addNav("reports", "▥   Analytics & Logs");
        } else if (role == Role.TEACHER) {
            addNav("courses", "▤   My Courses");
            addNav("questions", "☰   Question Bank");
            addNav("quizzes", "✎   Quiz Builder");
            int pendingCount = ctx.getRubricMarkingService().listPendingShortAnswers(user).size();
            addNav("marking", pendingCount > 0 ? "✓   Rubric Marking (" + pendingCount + ")" : "✓   Rubric Marking");
            addNav("reports", "▥   Reports & CSV");
        } else if (role == Role.STUDENT) {
            addNav("courses", "▤   My Courses");
            addNav("student-quizzes", "✎   Quizzes");
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Clean Eduva Sidebar Info Card
        VBox infoCard = new VBox(4);
        infoCard.getStyleClass().add("sidebar-info-card");
        Label infoTitle = new Label("Adaptive Learning");
        infoTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1E3A68;");
        Label infoSub = new Label("Local SQLite · Saved automatically");
        infoSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        infoSub.setWrapText(true);
        infoCard.getChildren().addAll(infoTitle, infoSub);

        Button logoutBtn = new Button("⏻   Sign Out");
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        UiAnimations.addPressScale(logoutBtn);
        logoutBtn.setOnAction(e -> ctx.showLogin());

        sidebar.getChildren().addAll(brandRow, menuLabel, navContainer, spacer, infoCard, logoutBtn);
        return sidebar;
    }

    private void addNav(String key, String label) {
        Button btn = new Button(label);
        btn.getStyleClass().add("nav-btn");
        UiAnimations.addPressScale(btn);
        btn.setOnAction(e -> navigate(key));
        navButtons.put(key, btn);
        navContainer.getChildren().add(btn);
    }

    private HBox buildTopbar() {
        User user = ctx.getCurrentUser();
        HBox topbar = new HBox(16);
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(2, pageTitle, pageSubtitle);
        pageTitle.getStyleClass().add("page-title");
        pageSubtitle.getStyleClass().add("page-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox userPill = new HBox(10);
        userPill.getStyleClass().add("user-pill");
        userPill.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(initials(user.getFullName()));
        avatar.getStyleClass().add("avatar-circle");
        VBox userMeta = new VBox(0);
        Label uName = new Label(user.getFullName());
        uName.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #0F172A;");
        Label uRole = new Label(user.getRole().name());
        uRole.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748B;");
        userMeta.getChildren().addAll(uName, uRole);
        userPill.getChildren().addAll(avatar, userMeta);
        UiAnimations.addHoverLift(userPill);

        topbar.getChildren().addAll(titles, spacer, userPill);
        return topbar;
    }

    public void navigate(String key) {
        navButtons.forEach((k, btn) -> {
            btn.getStyleClass().remove("nav-btn-active");
            if (k.equals(key)) {
                btn.getStyleClass().add("nav-btn-active");
            }
        });

        Node view;
        switch (key) {
            case "dashboard" -> {
                setHeader("Dashboard", "Overview and real-time insights for " + ctx.getCurrentUser().getFullName());
                view = new DashboardView(ctx, this);
            }
            case "users" -> {
                setHeader("User Accounts", "Create, edit, and activate or deactivate Admin, Teacher, and Student accounts");
                view = new UsersView(ctx);
            }
            case "courses" -> {
                setHeader(ctx.getCurrentUser().getRole() == Role.ADMIN ? "Courses & Enrollments" : "Courses",
                        ctx.getCurrentUser().getRole() == Role.ADMIN
                                ? "View all courses and manage student enrollments"
                                : "Manage courses and archive status");
                view = new CoursesView(ctx);
            }
            case "questions" -> {
                setHeader("Question Bank", "Search, filter, sort, and manage MCQ, True/False, and Short Answer questions");
                view = new QuestionBankView(ctx);
            }
            case "quizzes" -> {
                setHeader("Quiz Builder", "Compose quizzes from the question bank, set schedules, and publish");
                view = new QuizBuilderView(ctx);
            }
            case "marking" -> {
                setHeader("Rubric Marking", "Grade submitted short answers against question rubrics and provide feedback");
                view = new RubricMarkingView(ctx);
            }
            case "reports" -> {
                setHeader("Analytics & Reports", "Class performance metrics, hardest questions, CSV export, and activity logs");
                view = new ReportsView(ctx);
            }
            case "student-quizzes" -> {
                setHeader("Available Quizzes", "Start open quizzes or review completed quiz results");
                view = new StudentQuizzesView(ctx, this);
            }
            default -> {
                setHeader("Dashboard", "");
                view = new DashboardView(ctx, this);
            }
        }
        contentHost.getChildren().setAll(view);
        UiAnimations.fadeSlideIn(view, 12, 220);
    }

    public void launchTakeQuiz(Quiz quiz) {
        setHeader("Taking Quiz: " + quiz.getTitle(), "Answer all questions before the countdown reaches 00:00");
        Node view = new TakeQuizView(ctx, this, quiz);
        contentHost.getChildren().setAll(view);
        UiAnimations.fadeSlideIn(view, 14, 240);
    }

    private void setHeader(String title, String subtitle) {
        pageTitle.setText(title);
        pageSubtitle.setText(subtitle);
    }

    private String initials(String fullName) {
        if (fullName == null || fullName.isBlank()) return "U";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
