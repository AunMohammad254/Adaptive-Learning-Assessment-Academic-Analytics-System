package com.adaptivelearning.ui;

import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.util.ValidationUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Teacher "Preview Quiz as Student" modal so teachers can inspect every question before publishing (FR-08, FR-09).
 */
public final class QuizPreviewDialog {
    private QuizPreviewDialog() {}

    public static void show(AppContext ctx, Quiz quiz) {
        Stage dialog = new Stage();
        dialog.initOwner(ctx.getPrimaryStage());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Quiz Preview — " + quiz.getTitle());

        VBox root = new VBox(16);
        root.setPadding(new Insets(22));
        root.setPrefWidth(720);
        root.setPrefHeight(600);

        VBox header = new VBox(6);
        header.getStyleClass().add("hero-banner");
        Label title = new Label(quiz.getTitle() + " (Student Preview)");
        title.getStyleClass().add("hero-title");
        Label meta = new Label(String.format("Time Limit: %d min · Questions: %d · Total Marks: %.1f · Window: %s → %s",
                quiz.getTimeLimitMinutes(), quiz.getQuestions().size(), quiz.getTotalMarks(),
                ValidationUtil.formatDateTime(quiz.getOpenAt()), ValidationUtil.formatDateTime(quiz.getCloseAt())));
        meta.getStyleClass().add("hero-subtitle");
        meta.setWrapText(true);
        header.getChildren().addAll(title, meta);

        VBox list = new VBox(12);
        if (quiz.getQuestions().isEmpty()) {
            Label empty = new Label("No questions selected yet. Select at least one question before publishing (BR-04).");
            empty.getStyleClass().add("banner-warning");
            list.getChildren().add(empty);
        } else {
            int num = 1;
            for (Question q : quiz.getQuestions()) {
                VBox card = new VBox(6);
                card.getStyleClass().add("card");

                HBox qTop = new HBox(8);
                qTop.setAlignment(Pos.CENTER_LEFT);
                Label badge = new Label(q.getType().getDisplayName() + " · " + q.getMarks() + " pts");
                badge.getStyleClass().add("badge-info");
                Label diff = new Label(q.getTopic() + " · " + q.getDifficulty());
                diff.getStyleClass().add("badge-warning");
                qTop.getChildren().addAll(badge, diff);

                Label prompt = new Label(num++ + ". " + q.getText());
                prompt.setWrapText(true);
                prompt.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                card.getChildren().addAll(qTop, prompt);

                if (q instanceof MCQQuestion mcq) {
                    for (int i = 0; i < mcq.getOptions().size(); i++) {
                        boolean isCorrect = i == mcq.getCorrectOptionIndex();
                        Label opt = new Label((isCorrect ? "● " : "○ ") + mcq.getOptions().get(i) + (isCorrect ? "  [Correct]" : ""));
                        opt.setWrapText(true);
                        if (isCorrect) opt.setStyle("-fx-font-weight: bold;");
                        card.getChildren().add(opt);
                    }
                } else if (q instanceof TrueFalseQuestion tf) {
                    Label ans = new Label("Options: True / False  (Correct: " + tf.getCorrectAnswerSummary() + ")");
                    card.getChildren().add(ans);
                } else if (q instanceof ShortAnswerQuestion) {
                    Label rub = new Label("Written Response · Rubric: " + q.getCorrectAnswerSummary());
                    rub.setWrapText(true);
                    rub.setStyle("-fx-opacity: 0.85;");
                    card.getChildren().add(rub);
                }
                list.getChildren().add(card);
            }
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = new Button("Close Preview");
        closeBtn.getStyleClass().add("btn-primary");
        UiAnimations.addPressScale(closeBtn);
        closeBtn.setOnAction(e -> dialog.close());
        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(header, scroll, footer);

        Scene scene = new Scene(root);
        String cssPath = ctx.isDarkMode() ? "/css/eduva-dark.css" : "/css/eduva-theme.css";
        scene.getStylesheets().add(QuizPreviewDialog.class.getResource(cssPath).toExternalForm());
        dialog.setScene(scene);
        UiAnimations.fadeSlideIn(root, 12, 200);
        dialog.showAndWait();
    }
}
