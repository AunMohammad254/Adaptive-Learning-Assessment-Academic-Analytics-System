package com.adaptivelearning.ui.controller;

import atlantafx.base.controls.Notification;
import atlantafx.base.theme.Styles;
import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.AppLogo;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.HelpShortcutsDialog;
import com.adaptivelearning.ui.IconFactory;
import com.adaptivelearning.ui.UiAnimations;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.kordamp.ikonli.feather.Feather;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Eduva + Dark Glass Fusion Shell with animated collapsible sidebar (Style 2)
 * and live Light/Dark theme toggle pill (Style 4).
 */
public class MainShellView extends BorderPane {
    private static final double SIDEBAR_EXPANDED = 248;
    private static final double SIDEBAR_COLLAPSED = 78;

    private final AppContext ctx;
    private final VBox navContainer = new VBox(6);
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final Map<String, String> navTitles = new LinkedHashMap<>();
    private final Label pageTitle = new Label("Dashboard");
    private final Label pageSubtitle = new Label("");
    private final StackPane contentHost = new StackPane();
    private final StackPane rootOverlayHost = new StackPane();
    private final VBox toastLayer = new VBox(8);

    private VBox sidebar;
    private VBox brandHeader;
    private HBox brandRow;
    private AppLogo brandIcon;
    private VBox brandTexts;
    private Region brandSpacer;
    private Button collapseBtn;
    private Label menuLabel;
    private VBox infoCard;
    private Button logoutBtn;
    private Button themeToggleBtn;
    private boolean sidebarCollapsed = false;
    private String currentRoute = "dashboard";
    private TakeQuizView activeTakeQuizView = null;

    public MainShellView(AppContext ctx) {
        this.ctx = ctx;
        setLeft(buildSidebar());
        setTop(buildTopbar());
        contentHost.setPadding(new Insets(20, 26, 22, 26));

        toastLayer.setPickOnBounds(false);
        toastLayer.setAlignment(Pos.TOP_RIGHT);
        toastLayer.setPadding(new Insets(14, 24, 0, 0));
        toastLayer.setMouseTransparent(false);
        StackPane.setAlignment(toastLayer, Pos.TOP_RIGHT);

        rootOverlayHost.getChildren().addAll(contentHost, toastLayer);
        setCenter(rootOverlayHost);

        navigate("dashboard");

        // Global shortcuts: Ctrl+D toggles Light/Dark mode; F1 opens Quick Guide
        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.isControlDown() && e.getCode() == KeyCode.D) {
                toggleThemeAction();
                e.consume();
            } else if (e.getCode() == KeyCode.F1) {
                HelpShortcutsDialog.show(ctx);
                e.consume();
            }
        });
    }

    private VBox buildSidebar() {
        User user = ctx.getCurrentUser();
        sidebar = new VBox(14);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(SIDEBAR_EXPANDED);
        sidebar.setMinWidth(SIDEBAR_EXPANDED);
        sidebar.setMaxWidth(SIDEBAR_EXPANDED);

        // Brand Header + Collapse Toggle Button (Style 2)
        brandHeader = new VBox(8);
        brandHeader.setAlignment(Pos.CENTER);

        brandRow = new HBox(10);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        brandRow.setPadding(new Insets(0, 0, 4, 2));
        brandIcon = new AppLogo(38);

        brandTexts = new VBox(1);
        Label brandName = new Label("AdaptiveLearn");
        brandName.getStyleClass().add("brand-title");
        brandName.setStyle("-fx-font-size: 16px;");
        Label roleSub = new Label(user.getRole().name() + " PORTAL");
        roleSub.getStyleClass().add("brand-subtitle");
        brandTexts.getChildren().addAll(brandName, roleSub);

        brandSpacer = new Region();
        HBox.setHgrow(brandSpacer, Priority.ALWAYS);

        collapseBtn = new Button();
        collapseBtn.setGraphic(IconFactory.of(Feather.SIDEBAR, 15));
        collapseBtn.getStyleClass().add("btn-secondary");
        collapseBtn.setStyle("-fx-padding: 6 8 6 8;");
        collapseBtn.setTooltip(new Tooltip("Collapse / Expand Sidebar"));
        UiAnimations.addPressScale(collapseBtn);
        collapseBtn.setOnAction(e -> toggleSidebar());

        brandRow.getChildren().addAll(brandIcon, brandTexts, brandSpacer, collapseBtn);
        brandHeader.getChildren().setAll(brandRow);

        menuLabel = new Label("NAVIGATION");
        menuLabel.getStyleClass().add("nav-section-label");

        Role role = user.getRole();
        addNav("dashboard", Feather.GRID, "Dashboard");
        if (role == Role.ADMIN) {
            addNav("users", Feather.USERS, "User Accounts");
            addNav("courses", Feather.BOOK_OPEN, "Courses & Enrollments");
            addNav("reports", Feather.BAR_CHART_2, "Analytics & Logs");
        } else if (role == Role.TEACHER) {
            addNav("courses", Feather.BOOK_OPEN, "My Courses");
            addNav("questions", Feather.DATABASE, "Question Bank");
            addNav("quizzes", Feather.EDIT_3, "Quiz Builder");
            int pendingCount = ctx.getRubricMarkingService().listPendingShortAnswers(user).size();
            addNav("marking", Feather.CHECK_SQUARE, pendingCount > 0 ? "Rubric Marking (" + pendingCount + ")" : "Rubric Marking");
            addNav("reports", Feather.BAR_CHART_2, "Reports & CSV");
        } else if (role == Role.STUDENT) {
            addNav("courses", Feather.BOOK_OPEN, "My Courses");
            addNav("student-quizzes", Feather.EDIT_3, "Quizzes");
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        infoCard = new VBox(4);
        infoCard.getStyleClass().add("sidebar-info-card");
        Label infoTitle = new Label("Adaptive Learning");
        infoTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        Label infoSub = new Label("Local SQLite · Auto-saved");
        infoSub.setStyle("-fx-font-size: 11px; -fx-opacity: 0.75;");
        infoSub.setWrapText(true);
        infoCard.getChildren().addAll(infoTitle, infoSub);

        logoutBtn = new Button("Sign Out");
        logoutBtn.setGraphic(IconFactory.of(Feather.LOG_OUT, 15));
        logoutBtn.setGraphicTextGap(10);
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setTooltip(new Tooltip("Sign Out"));
        UiAnimations.addPressScale(logoutBtn);
        logoutBtn.setOnAction(e -> {
            if (activeTakeQuizView != null && !activeTakeQuizView.isSubmitted()) {
                if (!DialogUtil.confirm("Leave Active Quiz?",
                        "You have an active quiz in progress.",
                        "Signing out now will leave your attempt unsubmitted. Continue?")) {
                    return;
                }
                activeTakeQuizView.stopTimer();
                activeTakeQuizView = null;
            }
            ctx.showLogin();
        });

        sidebar.getChildren().addAll(brandHeader, menuLabel, navContainer, spacer, infoCard, logoutBtn);
        return sidebar;
    }

    private void toggleSidebar() {
        sidebarCollapsed = !sidebarCollapsed;
        double targetWidth = sidebarCollapsed ? SIDEBAR_COLLAPSED : SIDEBAR_EXPANDED;

        Timeline anim = new Timeline(
                new KeyFrame(Duration.millis(220),
                        new KeyValue(sidebar.prefWidthProperty(), targetWidth, Interpolator.EASE_BOTH),
                        new KeyValue(sidebar.minWidthProperty(), targetWidth, Interpolator.EASE_BOTH),
                        new KeyValue(sidebar.maxWidthProperty(), targetWidth, Interpolator.EASE_BOTH))
        );
        anim.play();

        if (sidebarCollapsed) {
            brandRow.getChildren().clear();
            brandHeader.getChildren().setAll(brandIcon, collapseBtn);
            collapseBtn.setMaxWidth(Double.MAX_VALUE);
        } else {
            collapseBtn.setMaxWidth(Region.USE_COMPUTED_SIZE);
            brandHeader.getChildren().clear();
            brandRow.getChildren().setAll(brandIcon, brandTexts, brandSpacer, collapseBtn);
            brandHeader.getChildren().setAll(brandRow);
        }

        brandTexts.setVisible(!sidebarCollapsed);
        brandTexts.setManaged(!sidebarCollapsed);
        menuLabel.setVisible(!sidebarCollapsed);
        menuLabel.setManaged(!sidebarCollapsed);
        infoCard.setVisible(!sidebarCollapsed);
        infoCard.setManaged(!sidebarCollapsed);

        navButtons.forEach((key, btn) -> {
            String title = navTitles.get(key);
            btn.setText(sidebarCollapsed ? "" : title);
            btn.getStyleClass().remove("nav-btn-collapsed");
            if (sidebarCollapsed) {
                btn.getStyleClass().add("nav-btn-collapsed");
            }
        });
        logoutBtn.setText(sidebarCollapsed ? "" : "Sign Out");
        logoutBtn.getStyleClass().remove("nav-btn-collapsed");
        if (sidebarCollapsed) {
            logoutBtn.getStyleClass().add("nav-btn-collapsed");
        }
    }

    private void addNav(String key, Feather icon, String label) {
        Button btn = new Button(label);
        btn.setGraphic(IconFactory.of(icon, 16));
        btn.setGraphicTextGap(12);
        btn.getStyleClass().add("nav-btn");
        btn.setTooltip(new Tooltip(label));
        UiAnimations.addPressScale(btn);
        btn.setOnAction(e -> navigate(key));
        navButtons.put(key, btn);
        navTitles.put(key, label);
        navContainer.getChildren().add(btn);
    }

    private HBox buildTopbar() {
        User user = ctx.getCurrentUser();
        HBox topbar = new HBox(14);
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(2, pageTitle, pageSubtitle);
        pageTitle.getStyleClass().add("page-title");
        pageSubtitle.getStyleClass().add("page-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Style 4 Live Light / Dark Mode Toggle Pill with Feather Sun/Moon Icon
        themeToggleBtn = new Button(ctx.isDarkMode() ? "Light" : "Dark");
        themeToggleBtn.setGraphic(IconFactory.of(ctx.isDarkMode() ? Feather.SUN : Feather.MOON, 15));
        themeToggleBtn.setGraphicTextGap(7);
        themeToggleBtn.getStyleClass().add("btn-secondary");
        themeToggleBtn.setStyle("-fx-background-radius: 18; -fx-border-radius: 18; -fx-padding: 7 14 7 14;");
        UiAnimations.addPressScale(themeToggleBtn);
        themeToggleBtn.setOnAction(e -> toggleThemeAction());

        HBox userPill = new HBox(10);
        userPill.getStyleClass().add("user-pill");
        userPill.setAlignment(Pos.CENTER_LEFT);
        userPill.setStyle("-fx-cursor: hand;");
        Label avatar = new Label(initials(user.getFullName()));
        avatar.getStyleClass().add("avatar-circle");
        VBox userMeta = new VBox(0);
        Label uName = new Label(user.getFullName());
        uName.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px;");
        Label uRole = new Label(user.getRole().name() + " · Password");
        uRole.setStyle("-fx-font-size: 10.5px; -fx-opacity: 0.7;");
        userMeta.getChildren().addAll(uName, uRole);
        userPill.getChildren().addAll(avatar, userMeta);
        Tooltip.install(userPill, new Tooltip("Click to change your password (Ctrl+D toggles Dark Mode)"));
        userPill.setOnMouseClicked(e -> openChangePasswordDialog());
        UiAnimations.addHoverLift(userPill);

        Button helpBtn = new Button();
        helpBtn.setGraphic(IconFactory.of(Feather.HELP_CIRCLE, 16));
        helpBtn.getStyleClass().add("btn-secondary");
        helpBtn.setStyle("-fx-background-radius: 18; -fx-border-radius: 18; -fx-min-width: 34; -fx-min-height: 34;");
        helpBtn.setTooltip(new Tooltip("Quick Guide & Keyboard Shortcuts (F1)"));
        UiAnimations.addPressScale(helpBtn);
        helpBtn.setOnAction(e -> HelpShortcutsDialog.show(ctx));

        topbar.getChildren().addAll(titles, spacer, helpBtn, themeToggleBtn, userPill);
        return topbar;
    }

    public void showToast(String message, boolean success) {
        Notification toast = new Notification(
                message,
                IconFactory.of(success ? Feather.CHECK_CIRCLE : Feather.ALERT_CIRCLE, 16)
        );
        toast.getStyleClass().addAll(Styles.ELEVATED_2, success ? Styles.SUCCESS : Styles.DANGER);
        toast.setMaxWidth(380);
        toast.setOnClose(e -> toastLayer.getChildren().remove(toast));
        toastLayer.getChildren().add(toast);
        UiAnimations.fadeSlideIn(toast, -10, 200);

        PauseTransition autoHide = new PauseTransition(Duration.seconds(3.5));
        autoHide.setOnFinished(e -> {
            FadeTransition out = new FadeTransition(Duration.millis(220), toast);
            out.setToValue(0);
            out.setOnFinished(ev -> toastLayer.getChildren().remove(toast));
            out.play();
        });
        autoHide.play();
    }

    private void toggleThemeAction() {
        ctx.toggleDarkMode();
        themeToggleBtn.setText(ctx.isDarkMode() ? "Light" : "Dark");
        themeToggleBtn.setGraphic(IconFactory.of(ctx.isDarkMode() ? Feather.SUN : Feather.MOON, 15));
        if (!"take-quiz".equals(currentRoute)) {
            navigate(currentRoute);
        }
        showToast("Switched to " + (ctx.isDarkMode() ? "Dark Glass" : "Eduva Light") + " theme", true);
    }

    private void openChangePasswordDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(ctx.getPrimaryStage());
        dialog.setTitle("Change My Password");
        dialog.setHeaderText("Update password for " + ctx.getCurrentUser().getUsername());

        PasswordField currentField = new PasswordField();
        currentField.setPromptText("Current password");
        PasswordField newField = new PasswordField();
        newField.setPromptText("New password (min 4 characters)");
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm new password");

        VBox content = new VBox(10,
                new Label("Current Password"), currentField,
                new Label("New Password"), newField,
                new Label("Confirm New Password"), confirmField
        );
        content.setPadding(new Insets(12));
        content.setPrefWidth(340);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            if (!newField.getText().equals(confirmField.getText())) {
                DialogUtil.showError("Password Mismatch", "New password and confirmation do not match.");
                return;
            }
            try {
                User updated = ctx.getUserService().changeOwnPassword(
                        ctx.getCurrentUser(), currentField.getText(), newField.getText());
                ctx.getSessionContext().setCurrentUser(updated);
                DialogUtil.showInfo("Password Updated", "Your password has been updated securely.");
            } catch (ValidationException ex) {
                DialogUtil.showError("Validation Error", String.join("\n", ex.getFieldErrors().values()));
            } catch (AppException ex) {
                DialogUtil.showError("Error", ex.getMessage());
            }
        });
    }

    public void navigate(String key) {
        if (activeTakeQuizView != null && !activeTakeQuizView.isSubmitted()) {
            if (!DialogUtil.confirm("Leave Active Quiz?",
                    "You have a timed quiz in progress.",
                    "Leaving now will stop the timer without submitting. Are you sure you want to leave?")) {
                return;
            }
            activeTakeQuizView.stopTimer();
            activeTakeQuizView = null;
        } else if (activeTakeQuizView != null) {
            activeTakeQuizView.stopTimer();
            activeTakeQuizView = null;
        }

        refreshTeacherMarkingBadge();
        currentRoute = key;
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

    private void refreshTeacherMarkingBadge() {
        User user = ctx.getCurrentUser();
        if (user != null && user.getRole() == Role.TEACHER && navButtons.containsKey("marking")) {
            int pendingCount = ctx.getRubricMarkingService().listPendingShortAnswers(user).size();
            String label = pendingCount > 0 ? "Rubric Marking (" + pendingCount + ")" : "Rubric Marking";
            navTitles.put("marking", label);
            Button btn = navButtons.get("marking");
            btn.setText(sidebarCollapsed ? "" : label);
        }
    }

    public void launchTakeQuiz(Quiz quiz) {
        currentRoute = "take-quiz";
        setHeader("Taking Quiz: " + quiz.getTitle(), "Answer all questions before the countdown reaches 00:00");
        TakeQuizView view = new TakeQuizView(ctx, this, quiz);
        activeTakeQuizView = view;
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
