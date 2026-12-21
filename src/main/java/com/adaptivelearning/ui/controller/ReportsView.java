package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.IconFactory;
import com.adaptivelearning.ui.RadialGauge;
import com.adaptivelearning.ui.StatusBadgeCell;
import com.adaptivelearning.ui.UiAnimations;
import org.kordamp.ikonli.feather.Feather;
import com.adaptivelearning.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Class Analytics, Score Chart, Top 3 Hardest Questions, CSV Export (FR-16, FR-17), and Activity Log (FR-20).
 */
public class ReportsView extends TabPane {
    private final AppContext ctx;

    private final ComboBox<Quiz> quizCombo = new ComboBox<>();
    private final Label avgValue = new Label("—");
    private final Label passValue = new Label("—");
    private final Label highValue = new Label("—");
    private final Label lowValue = new Label("—");
    private final BarChart<String, Number> scoreChart;
    private final StackPane gaugeHost = new StackPane();
    private final TableView<HardestQuestionStat> hardestTable = new TableView<>();
    private final TableView<Attempt> resultsTable = new TableView<>();
    private final Label exportBanner = new Label();

    public ReportsView(AppContext ctx) {
        this.ctx = ctx;
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 100, 20);
        yAxis.setLabel("Score %");
        scoreChart = new BarChart<>(xAxis, yAxis);
        scoreChart.setLegendVisible(false);
        scoreChart.setAnimated(true);
        scoreChart.setPrefHeight(200);

        Tab analyticsTab = new Tab("Quiz Analytics & CSV Export (FR-16, FR-17)", buildAnalyticsTab());
        Tab logsTab = new Tab("Activity Log (FR-20)", buildActivityLogTab());
        getTabs().addAll(analyticsTab, logsTab);
    }

    private ScrollPane buildAnalyticsTab() {
        VBox root = new VBox(16);
        root.setStyle("-fx-padding: 14 4 20 0;");

        HBox toolbar = new HBox(12);
        toolbar.getStyleClass().add("card");
        toolbar.setAlignment(Pos.CENTER_LEFT);

        List<Quiz> quizzes = ctx.getQuizService().listTeacherQuizzes(ctx.getCurrentUser());
        quizCombo.setItems(FXCollections.observableArrayList(quizzes));
        quizCombo.setPromptText("Select a quiz...");
        quizCombo.setPrefWidth(360);
        quizCombo.setOnAction(e -> refreshAnalytics());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("Export Results to CSV (FR-17)");
        exportBtn.setGraphic(IconFactory.of(Feather.DOWNLOAD, 14));
        exportBtn.setGraphicTextGap(6);
        exportBtn.getStyleClass().add("btn-success");
        UiAnimations.addPressScale(exportBtn);
        exportBtn.setOnAction(e -> exportCsv());

        toolbar.getChildren().addAll(new Label("Quiz:"), quizCombo, spacer, exportBtn);

        exportBanner.setMaxWidth(Double.MAX_VALUE);
        exportBanner.setVisible(false);
        exportBanner.setManaged(false);

        List<Node> kpiCards = List.of(
                kpi("AVERAGE SCORE", avgValue, "kpi-icon-blue", "AVG"),
                kpi("PASS RATE (≥50%)", passValue, "kpi-icon-green", "%"),
                kpi("HIGHEST SCORE", highValue, "kpi-icon-blue", "MAX"),
                kpi("LOWEST SCORE", lowValue, "kpi-icon-red", "MIN")
        );
        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(kpiCards);
        kpiCards.forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        UiAnimations.staggerIn(kpiCards, 65);

        HBox visualRow = new HBox(16);

        VBox chartCard = new VBox(8);
        chartCard.getStyleClass().add("card");
        HBox.setHgrow(chartCard, Priority.ALWAYS);
        Label chartTitle = new Label("Student Score Distribution (%)");
        chartTitle.getStyleClass().add("section-title");
        chartCard.getChildren().addAll(chartTitle, scoreChart);

        VBox gaugeCard = new VBox(10);
        gaugeCard.getStyleClass().add("card");
        gaugeCard.setAlignment(Pos.CENTER);
        gaugeCard.setPrefWidth(250);
        Label gTitle = new Label("Class Pass Ring");
        gTitle.getStyleClass().add("section-title");
        gaugeCard.getChildren().addAll(gTitle, gaugeHost);
        UiAnimations.addHoverLift(gaugeCard);

        visualRow.getChildren().addAll(chartCard, gaugeCard);

        HBox tablesRow = new HBox(16);

        VBox hardestCard = new VBox(10);
        hardestCard.getStyleClass().add("card");
        HBox.setHgrow(hardestCard, Priority.ALWAYS);
        Label hTitle = new Label("Top 3 Most-Missed Questions (FR-16)");
        hTitle.getStyleClass().add("section-title");
        hardestTable.setPrefHeight(220);
        hardestTable.setPlaceholder(new Label("No missed questions recorded for this quiz yet."));
        hardestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<HardestQuestionStat, String> hqCol = new TableColumn<>("Question");
        hqCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuestionText()));
        TableColumn<HardestQuestionStat, String> htCol = new TableColumn<>("Topic");
        htCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTopic()));
        TableColumn<HardestQuestionStat, String> hwCol = new TableColumn<>("Wrong");
        hwCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%d / %d (%.0f%%)", c.getValue().getWrongCount(),
                        c.getValue().getTotalAnswers(), c.getValue().getWrongRatePercentage())));
        hardestTable.getColumns().setAll(List.of(hqCol, htCol, hwCol));
        hardestCard.getChildren().addAll(hTitle, hardestTable);

        VBox resultsCard = new VBox(10);
        resultsCard.getStyleClass().add("card");
        HBox.setHgrow(resultsCard, Priority.ALWAYS);
        Label rTitle = new Label("Graded Student Results (Matches CSV)");
        rTitle.getStyleClass().add("section-title");
        resultsTable.setPrefHeight(220);
        resultsTable.setPlaceholder(new Label("No graded attempts for this quiz yet."));
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Attempt, String> stCol = new TableColumn<>("Student");
        stCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        TableColumn<Attempt, String> scCol = new TableColumn<>("Score");
        scCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.1f / %.1f", c.getValue().getTotalScore(), c.getValue().getMaxScore())));
        TableColumn<Attempt, String> pctCol = new TableColumn<>("Percentage");
        pctCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f%%", c.getValue().getPercentage())));
        TableColumn<Attempt, String> resCol = new TableColumn<>("Result");
        resCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isPassed() ? "PASS" : "FAIL"));
        resCol.setCellFactory(StatusBadgeCell.forStatus());
        resultsTable.getColumns().setAll(List.of(stCol, scCol, pctCol, resCol));
        resultsCard.getChildren().addAll(rTitle, resultsTable);

        tablesRow.getChildren().addAll(hardestCard, resultsCard);

        root.getChildren().addAll(toolbar, exportBanner, kpis, visualRow, tablesRow);
        if (!quizzes.isEmpty()) {
            Quiz best = quizzes.stream()
                    .filter(q -> ctx.getAnalyticsService().getQuizAnalytics(ctx.getCurrentUser(), q.getId()).getGradedAttemptCount() > 0)
                    .findFirst()
                    .orElse(quizzes.get(0));
            quizCombo.setValue(best);
            refreshAnalytics();
        }

        ScrollPane sp = new ScrollPane(root);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private VBox buildActivityLogTab() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("System Activity Log (FR-20)");
        title.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TableView<ActivityLog> table = new TableView<>();
        table.setPlaceholder(new Label("No activity recorded yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<ActivityLog, String> timeCol = new TableColumn<>("Timestamp");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(ValidationUtil.formatDateTime(c.getValue().getCreatedAt())));
        TableColumn<ActivityLog, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        TableColumn<ActivityLog, String> actCol = new TableColumn<>("Action");
        actCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAction()));
        actCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<ActivityLog, String> detCol = new TableColumn<>("Details");
        detCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetails()));
        table.getColumns().setAll(List.of(timeCol, userCol, actCol, detCol));

        Button exportLogBtn = new Button("Export Log CSV");
        exportLogBtn.setGraphic(IconFactory.of(Feather.DOWNLOAD, 14));
        exportLogBtn.setGraphicTextGap(6);
        exportLogBtn.getStyleClass().add("btn-success");
        UiAnimations.addPressScale(exportLogBtn);
        exportLogBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Activity Log as CSV");
            chooser.setInitialFileName("activity_log.csv");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
            File file = chooser.showSaveDialog(ctx.getPrimaryStage());
            if (file == null) return;
            try {
                ctx.getActivityLogService().exportLogsToCsv(ctx.getCurrentUser(), 500, file.toPath());
                DialogUtil.showInfo("Export Complete", "Activity log exported to:\n" + file.getAbsolutePath());
            } catch (AppException ex) {
                DialogUtil.showError("Export Failed", ex.getMessage());
            }
        });

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("btn-secondary");
        UiAnimations.addPressScale(refreshBtn);
        refreshBtn.setOnAction(e -> table.setItems(FXCollections.observableArrayList(
                ctx.getActivityLogService().getRecentLogs(ctx.getCurrentUser(), 100))));

        header.getChildren().addAll(title, spacer, exportLogBtn, refreshBtn);
        table.setItems(FXCollections.observableArrayList(
                ctx.getActivityLogService().getRecentLogs(ctx.getCurrentUser(), 100)));

        card.getChildren().addAll(header, table);
        return card;
    }

    private void refreshAnalytics() {
        Quiz q = quizCombo.getValue();
        if (q == null) return;
        try {
            QuizAnalyticsReport report = ctx.getAnalyticsService().getQuizAnalytics(ctx.getCurrentUser(), q.getId());
            scoreChart.getData().clear();
            if (report.getGradedAttemptCount() == 0) {
                avgValue.setText("—");
                passValue.setText("—");
                highValue.setText("—");
                lowValue.setText("—");
                gaugeHost.getChildren().setAll(new RadialGauge(0.0, "No Data", ctx.isDarkMode()));
            } else {
                avgValue.setText(String.format("%.1f / %.1f", report.getAverageScore(), report.getTotalMarks()));
                UiAnimations.animateNumber(passValue, report.getPassRatePercentage(), "%.1f%%", 400);
                UiAnimations.animateNumber(highValue, report.getHighestScore(), "%.1f", 400);
                UiAnimations.animateNumber(lowValue, report.getLowestScore(), "%.1f", 400);
                gaugeHost.getChildren().setAll(new RadialGauge(
                        report.getPassRatePercentage(),
                        report.getPassRatePercentage() >= 50 ? "Passing Rate" : "Low Pass Rate",
                        ctx.isDarkMode()));

                XYChart.Series<String, Number> series = new XYChart.Series<>();
                for (Attempt a : report.getGradedAttempts()) {
                    series.getData().add(new XYChart.Data<>(a.getStudentName(), a.getPercentage()));
                }
                scoreChart.getData().add(series);
            }
            hardestTable.setItems(FXCollections.observableArrayList(report.getHardestQuestions()));
            resultsTable.setItems(FXCollections.observableArrayList(report.getGradedAttempts()));
        } catch (AppException ex) {
            DialogUtil.showError("Analytics Error", ex.getMessage());
        }
    }

    private void exportCsv() {
        Quiz q = quizCombo.getValue();
        if (q == null) {
            DialogUtil.showInfo("Select Quiz", "Please select a quiz to export.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Quiz Results as CSV");
        chooser.setInitialFileName(q.getTitle().replaceAll("[^a-zA-Z0-9_-]", "_") + "_results.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(ctx.getPrimaryStage());
        if (file == null) return;

        try {
            ctx.getAnalyticsService().exportQuizResultsToCsv(ctx.getCurrentUser(), q.getId(), file.toPath());
            exportBanner.getStyleClass().setAll("banner-success");
            exportBanner.setText("Exported quiz results to " + file.getAbsolutePath());
            exportBanner.setVisible(true);
            exportBanner.setManaged(true);
            UiAnimations.fadeSlideIn(exportBanner, 6, 200);
        } catch (AppException ex) {
            exportBanner.getStyleClass().setAll("banner-error");
            exportBanner.setText(ex.getMessage());
            exportBanner.setVisible(true);
            exportBanner.setManaged(true);
            UiAnimations.shake(exportBanner);
        }
    }

    private HBox kpi(String label, Label valueLabel, String iconClass, String iconTxt) {
        HBox card = new HBox(10);
        card.getStyleClass().add("kpi-card");
        card.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.getStyleClass().add("kpi-label");
        valueLabel.getStyleClass().add("kpi-value");
        VBox col = new VBox(4, l, valueLabel);
        HBox.setHgrow(col, Priority.ALWAYS);
        Label icon = new Label(iconTxt);
        icon.getStyleClass().add(iconClass);
        icon.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;");
        card.getChildren().addAll(col, icon);
        UiAnimations.addHoverLift(card);
        return card;
    }
}
