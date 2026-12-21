package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Class Analytics, Top 3 Hardest Questions, CSV Export (FR-16, FR-17), and Activity Log (FR-20).
 */
public class ReportsView extends TabPane {
    private final AppContext ctx;

    private final ComboBox<Quiz> quizCombo = new ComboBox<>();
    private final Label avgValue = new Label("—");
    private final Label passValue = new Label("—");
    private final Label highValue = new Label("—");
    private final Label lowValue = new Label("—");
    private final TableView<HardestQuestionStat> hardestTable = new TableView<>();
    private final TableView<Attempt> resultsTable = new TableView<>();
    private final Label exportBanner = new Label();

    public ReportsView(AppContext ctx) {
        this.ctx = ctx;
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);

        Tab analyticsTab = new Tab("Quiz Analytics & CSV Export (FR-16, FR-17)", buildAnalyticsTab());
        Tab logsTab = new Tab("Activity Log (FR-20)", buildActivityLogTab());
        getTabs().addAll(analyticsTab, logsTab);
    }

    private VBox buildAnalyticsTab() {
        VBox root = new VBox(16);
        root.setStyle("-fx-padding: 14 0 0 0;");

        // Toolbar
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
        exportBtn.getStyleClass().add("btn-success");
        exportBtn.setOnAction(e -> exportCsv());

        toolbar.getChildren().addAll(new Label("Select Quiz:"), quizCombo, spacer, exportBtn);

        exportBanner.setMaxWidth(Double.MAX_VALUE);
        exportBanner.setVisible(false);
        exportBanner.setManaged(false);

        // 4 KPI Cards (FR-16)
        HBox kpis = new HBox(14,
                kpi("AVERAGE SCORE", avgValue, "kpi-icon-blue", "AVG"),
                kpi("PASS RATE (≥50%)", passValue, "kpi-icon-green", "%"),
                kpi("HIGHEST SCORE", highValue, "kpi-icon-blue", "MAX"),
                kpi("LOWEST SCORE", lowValue, "kpi-icon-red", "MIN")
        );
        kpis.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        // Bottom Row: Top 3 Most-Missed Questions + Student Results Table
        HBox tablesRow = new HBox(16);
        VBox.setVgrow(tablesRow, Priority.ALWAYS);

        VBox hardestCard = new VBox(10);
        hardestCard.getStyleClass().add("card");
        HBox.setHgrow(hardestCard, Priority.ALWAYS);
        Label hTitle = new Label("Top 3 Most-Missed Questions (FR-16)");
        hTitle.getStyleClass().add("section-title");
        hardestTable.setPlaceholder(new Label("No missed questions recorded for this quiz yet."));
        hardestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(hardestTable, Priority.ALWAYS);

        TableColumn<HardestQuestionStat, String> hqCol = new TableColumn<>("Question");
        hqCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuestionText()));
        TableColumn<HardestQuestionStat, String> htCol = new TableColumn<>("Topic");
        htCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTopic()));
        TableColumn<HardestQuestionStat, String> hwCol = new TableColumn<>("Wrong");
        hwCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%d / %d (%.0f%%)", c.getValue().getWrongCount(),
                        c.getValue().getTotalAnswers(), c.getValue().getWrongRatePercentage())));
        hardestTable.getColumns().addAll(hqCol, htCol, hwCol);
        hardestCard.getChildren().addAll(hTitle, hardestTable);

        VBox resultsCard = new VBox(10);
        resultsCard.getStyleClass().add("card");
        HBox.setHgrow(resultsCard, Priority.ALWAYS);
        Label rTitle = new Label("Graded Student Results (Matches CSV)");
        rTitle.getStyleClass().add("section-title");
        resultsTable.setPlaceholder(new Label("No graded attempts for this quiz yet."));
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        TableColumn<Attempt, String> stCol = new TableColumn<>("Student");
        stCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        TableColumn<Attempt, String> scCol = new TableColumn<>("Score");
        scCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.1f / %.1f", c.getValue().getTotalScore(), c.getValue().getMaxScore())));
        TableColumn<Attempt, String> pctCol = new TableColumn<>("Percentage");
        pctCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f%%", c.getValue().getPercentage())));
        TableColumn<Attempt, String> resCol = new TableColumn<>("Result");
        resCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isPassed() ? "PASS" : "FAIL"));
        resultsTable.getColumns().addAll(stCol, scCol, pctCol, resCol);
        resultsCard.getChildren().addAll(rTitle, resultsTable);

        tablesRow.getChildren().addAll(hardestCard, resultsCard);

        root.getChildren().addAll(toolbar, exportBanner, kpis, tablesRow);
        if (!quizzes.isEmpty()) {
            quizCombo.setValue(quizzes.get(0));
            refreshAnalytics();
        }
        return root;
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
        TableColumn<ActivityLog, String> detCol = new TableColumn<>("Details");
        detCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetails()));
        table.getColumns().addAll(timeCol, userCol, actCol, detCol);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> table.setItems(FXCollections.observableArrayList(
                ctx.getActivityLogService().getRecentLogs(ctx.getCurrentUser(), 100))));

        header.getChildren().addAll(title, spacer, refreshBtn);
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
            if (report.getGradedAttemptCount() == 0) {
                avgValue.setText("—");
                passValue.setText("—");
                highValue.setText("—");
                lowValue.setText("—");
            } else {
                avgValue.setText(String.format("%.1f / %.1f", report.getAverageScore(), report.getTotalMarks()));
                passValue.setText(String.format("%.1f%%", report.getPassRatePercentage()));
                highValue.setText(String.format("%.1f", report.getHighestScore()));
                lowValue.setText(String.format("%.1f", report.getLowestScore()));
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
        } catch (AppException ex) {
            exportBanner.getStyleClass().setAll("banner-error");
            exportBanner.setText(ex.getMessage());
            exportBanner.setVisible(true);
            exportBanner.setManaged(true);
        }
    }

    private HBox kpi(String label, Label valueLabel, String iconClass, String iconTxt) {
        HBox card = new HBox(10);
        card.getStyleClass().add("card");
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
        return card;
    }
}
