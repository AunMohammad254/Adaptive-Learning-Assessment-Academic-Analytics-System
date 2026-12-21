package com.adaptivelearning.ui;

import com.adaptivelearning.model.Answer;
import com.adaptivelearning.model.Attempt;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

/**
 * Rich Eduva-styled Result Review modal showing RadialGauge and per-question answer breakdown (FR-14).
 */
public final class ResultReviewDialog {
    private ResultReviewDialog() {}

    public static void show(AppContext ctx, Attempt attempt) {
        List<Long> qIds = attempt.getAnswers().stream().map(Answer::getQuestionId).toList();
        Map<Long, Question> questionsById = ctx.getAnalyticsService().getQuestionsByIds(qIds);

        Stage dialog = new Stage();
        dialog.initOwner(ctx.getPrimaryStage());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Quiz Result — " + attempt.getQuizTitle());

        VBox root = new VBox(16);
        root.setPadding(new Insets(22));
        root.setPrefWidth(720);
        root.setPrefHeight(600);

        // Top Summary Card with RadialGauge
        HBox summaryCard = new HBox(20);
        summaryCard.getStyleClass().add("card");
        summaryCard.setAlignment(Pos.CENTER_LEFT);

        RadialGauge gauge = new RadialGauge(
                attempt.getPercentage(),
                attempt.isPassed() ? "PASS" : "FAIL",
                ctx.isDarkMode()
        );

        VBox meta = new VBox(6);
        Label title = new Label(attempt.getCourseCode() + " · " + attempt.getQuizTitle());
        title.getStyleClass().add("page-title");
        title.setWrapText(true);
        Label scoreLbl = new Label(String.format("Final Score: %.2f / %.2f (%.1f%%)",
                attempt.getTotalScore(), attempt.getMaxScore(), attempt.getPercentage()));
        scoreLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Label statusBadge = new Label(attempt.isPassed() ? "PASSED (≥ 50%)" : "NEEDS PRACTICE (< 50%)");
        statusBadge.getStyleClass().add(attempt.isPassed() ? "badge-success" : "badge-danger");
        meta.getChildren().addAll(title, scoreLbl, statusBadge);
        HBox.setHgrow(meta, Priority.ALWAYS);

        summaryCard.getChildren().addAll(gauge, meta);

        // Per-Question Breakdown
        VBox list = new VBox(12);
        int idx = 1;
        for (Answer ans : attempt.getAnswers()) {
            Question q = questionsById.get(ans.getQuestionId());
            VBox qCard = new VBox(6);
            qCard.getStyleClass().add("card");

            double earned = ans.getMarksAwarded() != null ? ans.getMarksAwarded() : 0.0;
            boolean fullOrPass = ans.getMaxMarks() > 0 && (earned / ans.getMaxMarks()) >= 0.5;

            HBox qHeader = new HBox(10);
            qHeader.setAlignment(Pos.CENTER_LEFT);
            Label qTitle = new Label(idx++ + ". " + (q != null ? q.getText() : "Question #" + ans.getQuestionId()));
            qTitle.setWrapText(true);
            qTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px;");
            HBox.setHgrow(qTitle, Priority.ALWAYS);

            Label ptsPill = new Label(String.format("%.1f / %.1f pts", earned, ans.getMaxMarks()));
            ptsPill.getStyleClass().add(fullOrPass ? "badge-success" : "badge-danger");
            qHeader.getChildren().addAll(qTitle, ptsPill);

            String displayStudentAns = formatStudentAnswer(q, ans.getStudentAnswer());
            Label yourAns = new Label("Your Answer: " + displayStudentAns);
            yourAns.setWrapText(true);

            qCard.getChildren().addAll(qHeader, yourAns);

            if (q != null && !q.getCorrectAnswerSummary().isBlank()) {
                Label expected = new Label("Expected / Rubric: " + q.getCorrectAnswerSummary());
                expected.setWrapText(true);
                expected.setStyle("-fx-opacity: 0.80; -fx-font-size: 12px;");
                qCard.getChildren().add(expected);
            }
            if (ans.getFeedback() != null && !ans.getFeedback().isBlank()) {
                Label fb = new Label("Feedback: " + ans.getFeedback());
                fb.setWrapText(true);
                fb.getStyleClass().add(fullOrPass ? "banner-success" : "banner-warning");
                qCard.getChildren().add(fb);
            }
            list.getChildren().add(qCard);
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("btn-primary");
        UiAnimations.addPressScale(closeBtn);
        closeBtn.setOnAction(e -> dialog.close());
        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(summaryCard, scroll, footer);

        Scene scene = new Scene(root);
        String cssPath = ctx.isDarkMode() ? "/css/eduva-dark.css" : "/css/eduva-theme.css";
        scene.getStylesheets().add(ResultReviewDialog.class.getResource(cssPath).toExternalForm());
        dialog.setScene(scene);
        UiAnimations.fadeSlideIn(root, 12, 220);
        dialog.showAndWait();
    }

    private static String formatStudentAnswer(Question q, String raw) {
        if (raw == null || raw.isBlank()) return "(No answer provided)";
        if (q instanceof MCQQuestion mcq) {
            try {
                int idx = Integer.parseInt(raw.trim());
                if (idx >= 0 && idx < mcq.getOptions().size()) {
                    return mcq.getOptions().get(idx);
                }
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        return raw;
    }
}
