package com.adaptivelearning.ui.controller;

import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.ui.ActivityHeatmap;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.IconFactory;
import com.adaptivelearning.ui.InteractivePracticeDialog;
import com.adaptivelearning.ui.RadialGauge;
import com.adaptivelearning.ui.ResultReviewDialog;
import com.adaptivelearning.ui.StatusBadgeCell;
import com.adaptivelearning.ui.UiAnimations;
import org.kordamp.ikonli.feather.Feather;
import com.adaptivelearning.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Rich Eduva-styled Role Dashboard with animated KPI counters, interactive charts,
 * hover-lift cards, and smooth staggered entrances (FR-14, FR-15, FR-20).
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
        content.setPadding(new Insets(0, 6, 26, 0));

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
            case ADMIN -> "Manage Users →";
            case TEACHER -> "Open Rubric Marking →";
            case STUDENT -> "Take a Quiz →";
        });
        quickBtn.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #23477D; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 11 18 11 18; -fx-cursor: hand;");
        UiAnimations.addPressScale(quickBtn);
        quickBtn.setOnAction(e -> shell.navigate(switch (user.getRole()) {
            case ADMIN -> "users";
            case TEACHER -> "marking";
            case STUDENT -> "student-quizzes";
        }));

        HBox heroActions = new HBox(10, quickBtn);
        heroActions.setAlignment(Pos.CENTER_RIGHT);
        if (user.getRole() == Role.ADMIN) {
            Button resetDemoBtn = new Button("Reset Demo Data");
            resetDemoBtn.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-border-color: rgba(255,255,255,0.45); -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 16 10 16; -fx-cursor: hand;");
            UiAnimations.addPressScale(resetDemoBtn);
            resetDemoBtn.setOnAction(e -> {
                if (DialogUtil.confirm("Reset Demo Database (FR-18)",
                        "Restore the database to the fresh fictional demo dataset?",
                        "All current edits will be cleared and replaced with the clean seeded demo data.")) {
                    ctx.resetDemoData();
                    shell.navigate("dashboard");
                    shell.showToast("Database restored to fresh demo dataset.", true);
                }
            });
            heroActions.getChildren().add(resetDemoBtn);
        }

        hero.getChildren().addAll(texts, heroActions);
        return hero;
    }

    private void buildAdminDashboard(VBox content, User admin) {
        List<User> users = ctx.getUserService().listAllUsers(admin);
        List<Course> courses = ctx.getCourseService().getVisibleCourses(admin);
        List<ActivityLog> logs = ctx.getActivityLogService().getRecentLogs(admin, 20);
        long activeUsers = users.stream().filter(User::isActive).count();
        long activeCourses = courses.stream().filter(c -> !c.isArchived()).count();

        List<Node> kpiCards = List.of(
                kpiCard("TOTAL USERS", users.size(), "%d", "kpi-icon-blue", Feather.USERS, () -> shell.navigate("users")),
                kpiCard("ACTIVE ACCOUNTS", activeUsers, "%d", "kpi-icon-green", Feather.USER_CHECK, () -> shell.navigate("users")),
                kpiCard("ACTIVE COURSES", activeCourses, "%d", "kpi-icon-amber", Feather.BOOK_OPEN, () -> shell.navigate("courses")),
                kpiCard("RECENT EVENTS", logs.size(), "%d", "kpi-icon-blue", Feather.ACTIVITY, () -> shell.navigate("reports"))
        );
        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(kpiCards);
        kpiCards.forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        UiAnimations.staggerIn(kpiCards, 65);

        // Middle row: Activity Log + Active Ratio Gauge + Role Distribution PieChart
        HBox midRow = new HBox(16);

        VBox logCard = new VBox(12);
        logCard.getStyleClass().add("card");
        HBox.setHgrow(logCard, Priority.ALWAYS);
        Label title = new Label("Recent System Activity (FR-20)");
        title.getStyleClass().add("section-title");

        TableView<ActivityLog> table = new TableView<>();
        table.setPrefHeight(290);
        table.setPlaceholder(new Label("No activity recorded yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<ActivityLog, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(ValidationUtil.formatDateTime(c.getValue().getCreatedAt())));
        TableColumn<ActivityLog, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        TableColumn<ActivityLog, String> actCol = new TableColumn<>("Action");
        actCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAction()));
        actCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<ActivityLog, String> detCol = new TableColumn<>("Details");
        detCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetails()));
        table.getColumns().setAll(List.of(timeCol, userCol, actCol, detCol));
        table.setItems(FXCollections.observableArrayList(logs));
        logCard.getChildren().addAll(title, table);

        VBox chartCard = new VBox(10);
        chartCard.getStyleClass().add("card");
        chartCard.setPrefWidth(340);
        Label cTitle = new Label("Users by Role");
        cTitle.getStyleClass().add("section-title");
        long admins = users.stream().filter(u -> u.getRole() == Role.ADMIN).count();
        long teachers = users.stream().filter(u -> u.getRole() == Role.TEACHER).count();
        long students = users.stream().filter(u -> u.getRole() == Role.STUDENT).count();
        PieChart pie = new PieChart(FXCollections.observableArrayList(
                new PieChart.Data("Students (" + students + ")", students),
                new PieChart.Data("Teachers (" + teachers + ")", teachers),
                new PieChart.Data("Admins (" + admins + ")", admins)
        ));
        pie.setLabelsVisible(false);
        pie.setPrefHeight(270);
        chartCard.getChildren().addAll(cTitle, pie);

        VBox gaugeCard = new VBox(10);
        gaugeCard.getStyleClass().add("card");
        gaugeCard.setAlignment(Pos.CENTER);
        gaugeCard.setPrefWidth(220);
        Label gTitle = new Label("Active Ratio");
        gTitle.getStyleClass().add("section-title");
        double activePct = users.isEmpty() ? 0.0 : (activeUsers * 100.0 / users.size());
        gaugeCard.getChildren().addAll(gTitle, new RadialGauge(activePct, "Active Users", ctx.isDarkMode()));
        UiAnimations.addHoverLift(gaugeCard);

        midRow.getChildren().addAll(logCard, gaugeCard, chartCard);
        content.getChildren().addAll(kpis, midRow);
    }

    private void buildTeacherDashboard(VBox content, User teacher) {
        List<Course> courses = ctx.getCourseService().getVisibleCourses(teacher);
        List<Quiz> quizzes = ctx.getQuizService().listTeacherQuizzes(teacher);
        List<PendingMarkingItem> pending = ctx.getRubricMarkingService().listPendingShortAnswers(teacher);
        long publishedCount = quizzes.stream().filter(q -> q.getStatus() == QuizStatus.PUBLISHED).count();

        List<Node> kpiCards = List.of(
                kpiCard("MY COURSES", courses.size(), "%d", "kpi-icon-blue", Feather.BOOK_OPEN, () -> shell.navigate("courses")),
                kpiCard("TOTAL QUIZZES", quizzes.size(), "%d", "kpi-icon-green", Feather.EDIT_3, () -> shell.navigate("quizzes")),
                kpiCard("PUBLISHED", publishedCount, "%d", "kpi-icon-blue", Feather.CHECK_CIRCLE, () -> shell.navigate("quizzes")),
                kpiCard("WAITING MARKING", pending.size(), "%d",
                        pending.isEmpty() ? "kpi-icon-green" : "kpi-icon-red", Feather.CLOCK, () -> shell.navigate("marking"))
        );
        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(kpiCards);
        kpiCards.forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        UiAnimations.staggerIn(kpiCards, 65);

        HBox midRow = new HBox(16);

        VBox quizCard = new VBox(12);
        quizCard.getStyleClass().add("card");
        HBox.setHgrow(quizCard, Priority.ALWAYS);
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
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEffectiveStatus(LocalDateTime.now()).name()));
        statusCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<Quiz, String> marksCol = new TableColumn<>("Marks");
        marksCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().getTotalMarks())));
        table.getColumns().setAll(List.of(courseCol, titleCol, statusCol, marksCol));
        table.setItems(FXCollections.observableArrayList(quizzes));
        quizCard.getChildren().addAll(title, table);

        // Class Pass Rate BarChart across quizzes
        VBox chartCard = new VBox(10);
        chartCard.getStyleClass().add("card");
        chartCard.setPrefWidth(390);
        Label cTitle = new Label("Quiz Pass Rate (%)");
        cTitle.getStyleClass().add("section-title");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 100, 25);
        yAxis.setLabel("Pass %");
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(265);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<Long, Double> passRatesByQuiz = ctx.getAnalyticsService().getTeacherQuizPassRates(teacher);
        double avgPass = 0.0;
        int counted = 0;
        for (Quiz q : quizzes) {
            Double rate = passRatesByQuiz.get(q.getId());
            if (rate != null) {
                avgPass += rate;
                counted++;
                String label = q.getTitle().length() > 14 ? q.getTitle().substring(0, 14) + "…" : q.getTitle();
                series.getData().add(new XYChart.Data<>(label, rate));
            }
        }
        barChart.getData().add(series);
        chartCard.getChildren().addAll(cTitle, barChart);

        VBox gaugeCard = new VBox(10);
        gaugeCard.getStyleClass().add("card");
        gaugeCard.setAlignment(Pos.CENTER);
        gaugeCard.setPrefWidth(220);
        Label gTitle = new Label("Overall Pass Rate");
        gTitle.getStyleClass().add("section-title");
        double overallPass = counted > 0 ? (avgPass / counted) : 0.0;
        gaugeCard.getChildren().addAll(gTitle, new RadialGauge(overallPass, overallPass >= 50 ? "On Track" : "Needs Review", ctx.isDarkMode()));
        UiAnimations.addHoverLift(gaugeCard);

        midRow.getChildren().addAll(quizCard, gaugeCard, chartCard);
        content.getChildren().addAll(kpis, midRow);
    }

    private void buildStudentDashboard(VBox content, User student) {
        List<Course> courses = ctx.getCourseService().getVisibleCourses(student);
        StudentProgressReport progress = ctx.getAnalyticsService().getStudentProgress(student);

        List<Node> kpiCards = List.of(
                kpiCard("ENROLLED COURSES", courses.size(), "%d", "kpi-icon-blue", Feather.BOOK_OPEN, () -> shell.navigate("courses")),
                kpiCard("OVERALL AVERAGE", progress.getOverallAveragePercentage(), "%.1f%%", "kpi-icon-green", Feather.TRENDING_UP, null),
                kpiCard("QUIZ ATTEMPTS", progress.getPastAttempts().size(), "%d", "kpi-icon-amber", Feather.EDIT_3, () -> shell.navigate("student-quizzes")),
                kpiCard("WEAK TOPICS (<50%)", progress.getWeakTopics().size(), "%d",
                        progress.getWeakTopics().isEmpty() ? "kpi-icon-green" : "kpi-icon-red", Feather.TARGET, null)
        );
        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(kpiCards);
        kpiCards.forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        UiAnimations.staggerIn(kpiCards, 65);

        // Bento Visual Row: Radial Mastery Gauge + 28-Day Activity Heatmap (Style 2 + 4)
        HBox bentoRow = new HBox(16);

        VBox gaugeCard = new VBox(10);
        gaugeCard.getStyleClass().add("card");
        gaugeCard.setAlignment(Pos.CENTER);
        gaugeCard.setPrefWidth(260);
        Label gTitle = new Label("Mastery Gauge");
        gTitle.getStyleClass().add("section-title");
        double avg = progress.getOverallAveragePercentage();
        String tier = avg >= 75 ? "Above Average" : (avg >= 50 ? "Passing" : "Needs Practice");
        gaugeCard.getChildren().addAll(gTitle, new RadialGauge(avg, tier, ctx.isDarkMode()));
        UiAnimations.addHoverLift(gaugeCard);

        VBox heatmapCard = new VBox(10);
        heatmapCard.getStyleClass().add("card");
        HBox.setHgrow(heatmapCard, Priority.ALWAYS);
        Label hTitle = new Label("Learning Activity Heatmap (Last 28 Days)");
        hTitle.getStyleClass().add("section-title");
        heatmapCard.getChildren().addAll(hTitle, new ActivityHeatmap(progress.getPastAttempts(), ctx.isDarkMode()));

        bentoRow.getChildren().addAll(gaugeCard, heatmapCard);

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
        stCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<Attempt, String> scCol = new TableColumn<>("Score");
        scCol.setCellValueFactory(c -> {
            Attempt a = c.getValue();
            if (a.getStatus() != AttemptStatus.GRADED) {
                return new SimpleStringProperty("Pending teacher marking");
            }
            return new SimpleStringProperty(String.format("%.1f / %.1f (%.1f%%)",
                    a.getTotalScore(), a.getMaxScore(), a.getPercentage()));
        });
        attTable.getColumns().setAll(List.of(qCol, stCol, scCol));
        attTable.setItems(FXCollections.observableArrayList(progress.getPastAttempts()));

        Button viewResBtn = new Button("View Selected Result & Feedback");
        viewResBtn.getStyleClass().add("btn-secondary");
        UiAnimations.addPressScale(viewResBtn);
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
            ResultReviewDialog.show(ctx, selected);
        });
        attemptsCard.getChildren().addAll(attTitle, attTable, viewResBtn);

        // Topic Mastery Card with Smooth Animated Progress Bars
        VBox topicsCard = new VBox(12);
        topicsCard.getStyleClass().add("card");
        topicsCard.setPrefWidth(370);
        Label topTitle = new Label("Average Score per Topic");
        topTitle.getStyleClass().add("section-title");
        topicsCard.getChildren().add(topTitle);

        if (progress.getTopicPerformances().isEmpty()) {
            topicsCard.getChildren().add(new Label("Complete a graded quiz to see topic mastery."));
        } else {
            for (TopicPerformance tp : progress.getTopicPerformances()) {
                VBox row = new VBox(5);
                HBox labelRow = new HBox(8);
                labelRow.setAlignment(Pos.CENTER_LEFT);
                Label lbl = new Label(tp.getTopic());
                lbl.setStyle(tp.isWeak()
                        ? (ctx.isDarkMode() ? "-fx-text-fill: #FB7185; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;")
                        : "-fx-font-weight: 600;");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Label pct = new Label(String.format("%.1f%%", tp.getAveragePercentage()));
                pct.getStyleClass().add(tp.isWeak() ? "badge-danger" : "badge-info");
                labelRow.getChildren().addAll(lbl, sp, pct);

                ProgressBar bar = new ProgressBar(0);
                bar.setMaxWidth(Double.MAX_VALUE);
                bar.setStyle(tp.isWeak() ? "-fx-accent: #EF4444;" : "-fx-accent: #0E8EE9;");
                UiAnimations.animateProgress(bar, tp.getAveragePercentage() / 100.0, 550);
                row.getChildren().addAll(labelRow, bar);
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
            List<Node> recBoxes = new ArrayList<>();
            for (WeakTopicRecommendation rec : progress.getWeakTopics()) {
                VBox topicBox = new VBox(8);
                topicBox.setStyle(ctx.isDarkMode()
                        ? "-fx-background-color: rgba(251,113,133,0.10); -fx-border-color: rgba(251,113,133,0.35); -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;"
                        : "-fx-background-color: #FEF2F2; -fx-border-color: #FECACA; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;");
                HBox topicHeader = new HBox(10);
                topicHeader.setAlignment(Pos.CENTER_LEFT);
                Label header = new Label(String.format("%s — Current Average: %.1f%% (Up to 3 Practice Questions)",
                        rec.getTopic(), rec.getAveragePercentage()));
                header.setStyle(ctx.isDarkMode()
                        ? "-fx-text-fill: #FB7185; -fx-font-weight: bold; -fx-font-size: 13.5px;"
                        : "-fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-font-size: 13.5px;");
                Region hSp = new Region();
                HBox.setHgrow(hSp, Priority.ALWAYS);
                Button practiceBtn = new Button("Start Interactive Practice →");
                practiceBtn.getStyleClass().add("btn-primary");
                UiAnimations.addPressScale(practiceBtn);
                practiceBtn.setOnAction(e -> InteractivePracticeDialog.show(ctx, rec));
                topicHeader.getChildren().addAll(header, hSp, practiceBtn);
                topicBox.getChildren().add(topicHeader);

                int idx = 1;
                for (Question pq : rec.getPracticeQuestions()) {
                    VBox qRow = new VBox(5);
                    Label qLbl = new Label(String.format("%d. [%s · %s] %s",
                            idx++, pq.getType().getDisplayName(), pq.getDifficulty(), pq.getText()));
                    qLbl.setWrapText(true);
                    qLbl.setStyle("-fx-font-size: 12.5px;");

                    Label ansLbl = new Label("Answer / Rubric: " + pq.getCorrectAnswerSummary());
                    ansLbl.setWrapText(true);
                    ansLbl.setStyle(ctx.isDarkMode()
                            ? "-fx-text-fill: #34D399; -fx-font-weight: 600; -fx-font-size: 12px;"
                            : "-fx-text-fill: #15803D; -fx-font-weight: 600; -fx-font-size: 12px;");
                    ansLbl.setVisible(false);
                    ansLbl.setManaged(false);

                    Button toggle = new Button("Reveal Answer");
                    toggle.getStyleClass().add("btn-secondary");
                    UiAnimations.addPressScale(toggle);
                    toggle.setOnAction(e -> {
                        boolean show = !ansLbl.isVisible();
                        ansLbl.setVisible(show);
                        ansLbl.setManaged(show);
                        if (show) UiAnimations.fadeSlideIn(ansLbl, 6, 180);
                        toggle.setText(show ? "Hide Answer" : "Reveal Answer");
                    });
                    qRow.getChildren().addAll(qLbl, toggle, ansLbl);
                    topicBox.getChildren().add(qRow);
                }
                recBoxes.add(topicBox);
                weakCard.getChildren().add(topicBox);
            }
            UiAnimations.staggerIn(recBoxes, 80);
        }

        content.getChildren().addAll(kpis, bentoRow, midRow, weakCard);
    }

    private HBox kpiCard(String label, double numericValue, String format, String iconClass, Feather featherIcon, Runnable onClick) {
        HBox card = new HBox(12);
        card.getStyleClass().add("kpi-card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox texts = new VBox(4);
        Label l = new Label(label);
        l.getStyleClass().add("kpi-label");
        Label v = new Label("0");
        v.getStyleClass().add("kpi-value");
        UiAnimations.animateNumber(v, numericValue, format, 460);
        texts.getChildren().addAll(l, v);
        HBox.setHgrow(texts, Priority.ALWAYS);

        StackPane iconBox = new StackPane(IconFactory.of(featherIcon, 18));
        iconBox.getStyleClass().add(iconClass);

        card.getChildren().addAll(texts, iconBox);
        UiAnimations.addHoverLift(card);
        if (onClick != null) {
            card.setOnMouseClicked(e -> onClick.run());
        }
        return card;
    }
}
