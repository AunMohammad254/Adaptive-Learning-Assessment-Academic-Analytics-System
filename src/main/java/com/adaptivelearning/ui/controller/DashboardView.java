package com.adaptivelearning.ui.controller;

import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Role-adaptive Eduva Dashboard for Admin, Teacher, and Student (FR-14, FR-15, FR-20).
 */
public class DashboardView extends ScrollPane {
    private final AppContext ctx;
    private final MainShellView shell;

    public DashboardView(AppContext ctx, MainShellView shell) {
        this.ctx = ctx;
        this.shell = shell;
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);

        VBox content = new VBox(18);
        content.setPadding(new Insets(0, 4, 24, 0));

        User user = ctx.getCurrentUser();
        content.getChildren().add(buildHeroBanner(user));

        switch (user.getRole()) {
            case ADMIN -> buildAdminDashboard(content, user);
            case TEACHER -> buildTeacherDashboard(content, user);
            case STUDENT -> buildStudentDashboard(content, user);
        }

        setContent(content);
    }

    private HBox buildHeroBanner(User user) {
        HBox hero = new HBox(20);
        hero.getStyleClass().add("hero-banner");
        hero.setAlignment(Pos.CENTER_LEFT);

        VBox texts = new VBox(6);
        Label greeting = new Label("Good day, " + user.getFullName() + "!");
        greeting.getStyleClass().add("hero-title");
        String msg = switch (user.getRole()) {
            case ADMIN -> "Manage institute users, course enrollments, and audit activity from one workspace.";
            case TEACHER -> "Build question banks, publish timed quizzes, mark short answers with rubrics, and inspect class analytics.";
            case STUDENT -> "Track your quiz results, monitor topic mastery, and practise weak topics below 50%.";
        };
        Label sub = new Label(msg);
        sub.getStyleClass().add("hero-subtitle");
        sub.setWrapText(true);
        texts.getChildren().addAll(greeting, sub);
        HBox.setHgrow(texts, Priority.ALWAYS);

        Button quickBtn = new Button(switch (user.getRole()) {
            case ADMIN -> "Manage Users";
            case TEACHER -> "Open Rubric Marking";
            case STUDENT -> "Take a Quiz";
        });
        quickBtn.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #23477D; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 18 10 18; -fx-cursor: hand;");
        quickBtn.setOnAction(e -> shell.navigate(switch (user.getRole()) {
            case ADMIN -> "users";
            case TEACHER -> "marking";
            case STUDENT -> "student-quizzes";
        }));

        hero.getChildren().addAll(texts, quickBtn);
        return hero;
    }

    private void buildAdminDashboard(VBox content, User admin) {
        List<User> users = ctx.getUserService().listAllUsers(admin);
        List<Course> courses = ctx.getCourseService().getVisibleCourses(admin);
        List<ActivityLog> logs = ctx.getActivityLogService().getRecentLogs(admin, 20);
        long activeUsers = users.stream().filter(User::isActive).count();
        long activeCourses = courses.stream().filter(c -> !c.isArchived()).count();

        HBox kpis = new HBox(14,
                kpiCard("TOTAL USERS", String.valueOf(users.size()), "kpi-icon-blue", "U"),
                kpiCard("ACTIVE ACCOUNTS", String.valueOf(activeUsers), "kpi-icon-green", "A"),
                kpiCard("ACTIVE COURSES", String.valueOf(activeCourses), "kpi-icon-amber", "C"),
                kpiCard("RECENT EVENTS", String.valueOf(logs.size()), "kpi-icon-blue", "L")
        );
        kpis.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        VBox logCard = new VBox(12);
        logCard.getStyleClass().add("card");
        Label title = new Label("Recent System Activity (FR-20)");
        title.getStyleClass().add("section-title");

        TableView<ActivityLog> table = new TableView<>();
        table.setPrefHeight(300);
        table.setPlaceholder(new Label("No activity recorded yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<ActivityLog, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(ValidationUtil.formatDateTime(c.getValue().getCreatedAt())));
        TableColumn<ActivityLog, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        TableColumn<ActivityLog, String> actCol = new TableColumn<>("Action");
        actCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAction()));
        TableColumn<ActivityLog, String> detCol = new TableColumn<>("Details");
        detCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetails()));
        table.getColumns().addAll(timeCol, userCol, actCol, detCol);
        table.setItems(FXCollections.observableArrayList(logs));

        logCard.getChildren().addAll(title, table);
        content.getChildren().addAll(kpis, logCard);
    }

    private void buildTeacherDashboard(VBox content, User teacher) {
        List<Course> courses = ctx.getCourseService().getVisibleCourses(teacher);
        List<Quiz> quizzes = ctx.getQuizService().listTeacherQuizzes(teacher);
        List<PendingMarkingItem> pending = ctx.getRubricMarkingService().listPendingShortAnswers(teacher);
        long publishedCount = quizzes.stream().filter(q -> q.getStatus() == QuizStatus.PUBLISHED).count();

        HBox kpis = new HBox(14,
                kpiCard("MY COURSES", String.valueOf(courses.size()), "kpi-icon-blue", "C"),
                kpiCard("TOTAL QUIZZES", String.valueOf(quizzes.size()), "kpi-icon-green", "Q"),
                kpiCard("PUBLISHED QUIZZES", String.valueOf(publishedCount), "kpi-icon-blue", "P"),
                kpiCard("WAITING MARKING", String.valueOf(pending.size()),
                        pending.isEmpty() ? "kpi-icon-green" : "kpi-icon-red", "M")
        );
        kpis.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        VBox quizCard = new VBox(12);
        quizCard.getStyleClass().add("card");
        Label title = new Label("My Quizzes Overview");
        title.getStyleClass().add("section-title");

        TableView<Quiz> table = new TableView<>();
        table.setPrefHeight(280);
        table.setPlaceholder(new Label("No quizzes yet — create one in Quiz Builder."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Quiz, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode()));
        TableColumn<Quiz, String> titleCol = new TableColumn<>("Quiz Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        TableColumn<Quiz, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        TableColumn<Quiz, String> marksCol = new TableColumn<>("Total Marks");
        marksCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().getTotalMarks())));
        TableColumn<Quiz, String> closeCol = new TableColumn<>("Close Date");
        closeCol.setCellValueFactory(c -> new SimpleStringProperty(ValidationUtil.formatDateTime(c.getValue().getCloseAt())));
        table.getColumns().addAll(courseCol, titleCol, statusCol, marksCol, closeCol);
        table.setItems(FXCollections.observableArrayList(quizzes));

        quizCard.getChildren().addAll(title, table);
        content.getChildren().addAll(kpis, quizCard);
    }

    private void buildStudentDashboard(VBox content, User student) {
        List<Course> courses = ctx.getCourseService().getVisibleCourses(student);
        StudentProgressReport progress = ctx.getAnalyticsService().getStudentProgress(student);

        HBox kpis = new HBox(14,
                kpiCard("ENROLLED COURSES", String.valueOf(courses.size()), "kpi-icon-blue", "C"),
                kpiCard("OVERALL AVERAGE", String.format("%.1f%%", progress.getOverallAveragePercentage()), "kpi-icon-green", "%"),
                kpiCard("ATTEMPTS", String.valueOf(progress.getPastAttempts().size()), "kpi-icon-amber", "Q"),
                kpiCard("WEAK TOPICS (<50%)", String.valueOf(progress.getWeakTopics().size()),
                        progress.getWeakTopics().isEmpty() ? "kpi-icon-green" : "kpi-icon-red", "!")
        );
        kpis.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        // Middle Row: Past Attempts + Topic Mastery
        HBox midRow = new HBox(16);

        VBox attemptsCard = new VBox(10);
        attemptsCard.getStyleClass().add("card");
        HBox.setHgrow(attemptsCard, Priority.ALWAYS);
        Label attTitle = new Label("Past Quiz Attempts (FR-14)");
        attTitle.getStyleClass().add("section-title");

        TableView<Attempt> attTable = new TableView<>();
        attTable.setPrefHeight(230);
        attTable.setPlaceholder(new Label("No quiz attempts yet — open Quizzes to start one."));
        attTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Attempt, String> qCol = new TableColumn<>("Quiz");
        qCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode() + " · " + c.getValue().getQuizTitle()));
        TableColumn<Attempt, String> stCol = new TableColumn<>("Status");
        stCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus() == AttemptStatus.GRADED ? "Graded" : "Pending"));
        TableColumn<Attempt, String> scCol = new TableColumn<>("Score");
        scCol.setCellValueFactory(c -> {
            Attempt a = c.getValue();
            // FR-14: Show score & percentage ONLY after all answers are marked
            if (a.getStatus() != AttemptStatus.GRADED) {
                return new SimpleStringProperty("Pending teacher marking");
            }
            return new SimpleStringProperty(String.format("%.1f / %.1f (%.1f%%)",
                    a.getTotalScore(), a.getMaxScore(), a.getPercentage()));
        });
        attTable.getColumns().addAll(qCol, stCol, scCol);
        attTable.setItems(FXCollections.observableArrayList(progress.getPastAttempts()));

        Button viewResBtn = new Button("View Selected Result & Feedback");
        viewResBtn.getStyleClass().add("btn-secondary");
        viewResBtn.setOnAction(e -> {
            Attempt selected = attTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                DialogUtil.showInfo("Select Attempt", "Please select an attempt from the table first.");
                return;
            }
            if (selected.getStatus() != AttemptStatus.GRADED) {
                DialogUtil.showInfo("Result Pending (FR-14)",
                        "This attempt still has written short answers waiting for teacher marking.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Quiz: %s\nScore: %.2f / %.2f (%.1f%%)\nResult: %s\n\nAnswer Feedback:\n",
                    selected.getQuizTitle(), selected.getTotalScore(), selected.getMaxScore(),
                    selected.getPercentage(), selected.isPassed() ? "PASS" : "FAIL"));
            int i = 1;
            for (Answer ans : selected.getAnswers()) {
                sb.append(String.format("%d. Marks: %.1f/%.1f — %s\n",
                        i++, ans.getMarksAwarded() != null ? ans.getMarksAwarded() : 0.0,
                        ans.getMaxMarks(),
                        ans.getFeedback() != null && !ans.getFeedback().isBlank() ? ans.getFeedback() : "Graded"));
            }
            DialogUtil.showInfo("Quiz Result", sb.toString());
        });
        attemptsCard.getChildren().addAll(attTitle, attTable, viewResBtn);

        // Topic Mastery Card
        VBox topicsCard = new VBox(12);
        topicsCard.getStyleClass().add("card");
        topicsCard.setPrefWidth(360);
        Label topTitle = new Label("Average Score per Topic");
        topTitle.getStyleClass().add("section-title");
        topicsCard.getChildren().add(topTitle);

        if (progress.getTopicPerformances().isEmpty()) {
            topicsCard.getChildren().add(new Label("Complete a graded quiz to see topic mastery."));
        } else {
            for (TopicPerformance tp : progress.getTopicPerformances()) {
                VBox row = new VBox(4);
                Label lbl = new Label(String.format("%s — %.1f%% %s",
                        tp.getTopic(), tp.getAveragePercentage(), tp.isWeak() ? "(Weak)" : ""));
                lbl.setStyle(tp.isWeak() ? "-fx-text-fill: #DC2626; -fx-font-weight: bold;" : "-fx-text-fill: #334155; -fx-font-weight: 600;");
                ProgressBar bar = new ProgressBar(Math.min(1.0, tp.getAveragePercentage() / 100.0));
                bar.setMaxWidth(Double.MAX_VALUE);
                bar.setStyle(tp.isWeak() ? "-fx-accent: #EF4444;" : "-fx-accent: #0E8EE9;");
                row.getChildren().addAll(lbl, bar);
                topicsCard.getChildren().add(row);
            }
        }

        midRow.getChildren().addAll(attemptsCard, topicsCard);

        // Weak Topics Adaptive Practice Panel (FR-15)
        VBox weakCard = new VBox(12);
        weakCard.getStyleClass().add("card");
        Label weakTitle = new Label("Adaptive Practice Recommendations (Weak Topics < 50%)");
        weakTitle.getStyleClass().add("section-title");
        weakCard.getChildren().add(weakTitle);

        if (progress.getWeakTopics().isEmpty()) {
            Label great = new Label("Great job! You currently have no weak topics below 50%.");
            great.getStyleClass().add("banner-success");
            weakCard.getChildren().add(great);
        } else {
            for (WeakTopicRecommendation rec : progress.getWeakTopics()) {
                VBox topicBox = new VBox(8);
                topicBox.setStyle("-fx-background-color: #FEF2F2; -fx-border-color: #FECACA; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 14;");
                Label header = new Label(String.format("%s — Current Average: %.1f%% (Up to 3 Practice Questions)",
                        rec.getTopic(), rec.getAveragePercentage()));
                header.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-font-size: 13.5px;");
                topicBox.getChildren().add(header);

                int idx = 1;
                for (Question pq : rec.getPracticeQuestions()) {
                    VBox qRow = new VBox(4);
                    Label qLbl = new Label(String.format("%d. [%s · %s] %s",
                            idx++, pq.getType().getDisplayName(), pq.getDifficulty(), pq.getText()));
                    qLbl.setWrapText(true);
                    qLbl.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 12.5px;");

                    Label ansLbl = new Label("Answer / Rubric: " + pq.getCorrectAnswerSummary());
                    ansLbl.setWrapText(true);
                    ansLbl.setStyle("-fx-text-fill: #15803D; -fx-font-weight: 600; -fx-font-size: 12px;");
                    ansLbl.setVisible(false);
                    ansLbl.setManaged(false);

                    Button toggle = new Button("Reveal Answer");
                    toggle.getStyleClass().add("btn-secondary");
                    toggle.setOnAction(e -> {
                        boolean show = !ansLbl.isVisible();
                        ansLbl.setVisible(show);
                        ansLbl.setManaged(show);
                        toggle.setText(show ? "Hide Answer" : "Reveal Answer");
                    });
                    qRow.getChildren().addAll(qLbl, toggle, ansLbl);
                    topicBox.getChildren().add(qRow);
                }
                weakCard.getChildren().add(topicBox);
            }
        }

        content.getChildren().addAll(kpis, midRow, weakCard);
    }

    private HBox kpiCard(String label, String value, String iconClass, String iconText) {
        HBox card = new HBox(12);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox texts = new VBox(4);
        Label l = new Label(label);
        l.getStyleClass().add("kpi-label");
        Label v = new Label(value);
        v.getStyleClass().add("kpi-value");
        texts.getChildren().addAll(l, v);
        HBox.setHgrow(texts, Priority.ALWAYS);

        Label icon = new Label(iconText);
        icon.getStyleClass().add(iconClass);

        card.getChildren().addAll(texts, icon);
        return card;
    }
}
