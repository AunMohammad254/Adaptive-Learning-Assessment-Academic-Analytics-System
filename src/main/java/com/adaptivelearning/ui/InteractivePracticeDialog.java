package com.adaptivelearning.ui;

import com.adaptivelearning.model.WeakTopicRecommendation;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

/**
 * Interactive Adaptive Practice modal for Weak Topics (<50%) allowing students to answer
 * practice questions with instant self-check feedback without affecting graded scores (FR-15).
 */
public final class InteractivePracticeDialog {
    private InteractivePracticeDialog() {}

    public static void show(AppContext ctx, WeakTopicRecommendation rec) {
        List<Question> questions = rec.getPracticeQuestions();
        if (questions == null || questions.isEmpty()) {
            DialogUtil.showInfo("No Practice Questions", "No practice questions are available for " + rec.getTopic() + " yet.");
            return;
        }

        Stage dialog = new Stage();
        dialog.initOwner(ctx.getPrimaryStage());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Adaptive Practice — " + rec.getTopic());

        VBox root = new VBox(16);
        root.setPadding(new Insets(22));
        root.setPrefWidth(680);
        root.setPrefHeight(540);

        HBox header = new HBox(12);
        header.getStyleClass().add("hero-banner");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox hText = new VBox(4);
        Label hTitle = new Label("Adaptive Practice: " + rec.getTopic());
        hTitle.getStyleClass().add("hero-title");
        Label hSub = new Label(String.format("Current Mastery: %.1f%% · Self-check practice (ungraded)", rec.getAveragePercentage()));
        hSub.getStyleClass().add("hero-subtitle");
        hText.getChildren().addAll(hTitle, hSub);
        header.getChildren().add(hText);

        VBox qHost = new VBox(14);
        qHost.getStyleClass().add("card");
        VBox.setVgrow(qHost, Priority.ALWAYS);

        Label progressLbl = new Label();
        progressLbl.getStyleClass().add("badge-info");

        Button prevBtn = new Button("← Previous");
        prevBtn.getStyleClass().add("btn-secondary");
        Button nextBtn = new Button("Next →");
        nextBtn.getStyleClass().add("btn-primary");
        Button closeBtn = new Button("Finish Practice");
        closeBtn.getStyleClass().add("btn-success");
        closeBtn.setOnAction(e -> dialog.close());
        UiAnimations.addPressScale(prevBtn);
        UiAnimations.addPressScale(nextBtn);
        UiAnimations.addPressScale(closeBtn);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox footer = new HBox(10, prevBtn, nextBtn, sp, progressLbl, closeBtn);
        footer.setAlignment(Pos.CENTER_LEFT);

        final int[] index = {0};

        Runnable render = () -> {
            Question q = questions.get(index[0]);
            progressLbl.setText("Practice " + (index[0] + 1) + " of " + questions.size());
            prevBtn.setDisable(index[0] == 0);
            nextBtn.setDisable(index[0] == questions.size() - 1);

            qHost.getChildren().clear();
            Label meta = new Label(q.getType().getDisplayName() + " · " + q.getDifficulty() + " · " + q.getMarks() + " pts");
            meta.getStyleClass().add("badge-warning");

            Label prompt = new Label((index[0] + 1) + ". " + q.getText());
            prompt.setWrapText(true);
            prompt.getStyleClass().add("quiz-prompt");

            Label feedback = new Label();
            feedback.setWrapText(true);
            feedback.setMaxWidth(Double.MAX_VALUE);
            feedback.setVisible(false);
            feedback.setManaged(false);

            qHost.getChildren().addAll(meta, prompt);

            final String[] selectedVal = {""};
            if (q instanceof MCQQuestion mcq) {
                ToggleGroup grp = new ToggleGroup();
                VBox opts = new VBox(8);
                for (int i = 0; i < mcq.getOptions().size(); i++) {
                    final int idxVal = i;
                    RadioButton rb = new RadioButton(mcq.getOptions().get(i));
                    rb.setToggleGroup(grp);
                    rb.setWrapText(true);
                    rb.getStyleClass().add("quiz-option");
                    rb.setMaxWidth(Double.MAX_VALUE);
                    rb.setOnAction(e -> selectedVal[0] = String.valueOf(idxVal));
                    opts.getChildren().add(rb);
                }
                qHost.getChildren().add(opts);
            } else if (q instanceof TrueFalseQuestion) {
                ToggleGroup grp = new ToggleGroup();
                RadioButton t = new RadioButton("True");
                RadioButton f = new RadioButton("False");
                t.setToggleGroup(grp);
                f.setToggleGroup(grp);
                t.getStyleClass().add("quiz-option");
                f.getStyleClass().add("quiz-option");
                t.setMaxWidth(Double.MAX_VALUE);
                f.setMaxWidth(Double.MAX_VALUE);
                t.setOnAction(e -> selectedVal[0] = "true");
                f.setOnAction(e -> selectedVal[0] = "false");
                qHost.getChildren().add(new VBox(8, t, f));
            } else {
                TextArea area = new TextArea();
                area.setPromptText("Draft your practice response, then click Check Answer to compare with the rubric...");
                area.setWrapText(true);
                area.setPrefRowCount(4);
                area.textProperty().addListener((o, ov, nv) -> selectedVal[0] = nv);
                qHost.getChildren().add(area);
            }

            Button checkBtn = new Button("Check Answer");
            checkBtn.getStyleClass().add("btn-accent");
            UiAnimations.addPressScale(checkBtn);
            checkBtn.setOnAction(e -> {
                if (q.isAutoGradable()) {
                    if (selectedVal[0].isBlank()) {
                        feedback.getStyleClass().setAll("banner-warning");
                        feedback.setText("Please select an option first.");
                    } else if (q.grade(selectedVal[0]) > 0) {
                        feedback.getStyleClass().setAll("banner-success");
                        feedback.setText("✓ Correct! Well done — expected answer: " + q.getCorrectAnswerSummary());
                    } else {
                        feedback.getStyleClass().setAll("banner-error");
                        feedback.setText("✗ Not quite. Correct answer: " + q.getCorrectAnswerSummary());
                    }
                } else {
                    feedback.getStyleClass().setAll("banner-success");
                    feedback.setText("Model Rubric Criteria: " + q.getCorrectAnswerSummary());
                }
                feedback.setVisible(true);
                feedback.setManaged(true);
                UiAnimations.fadeSlideIn(feedback, 6, 180);
            });

            qHost.getChildren().addAll(checkBtn, feedback);
            UiAnimations.fadeSlideIn(qHost, 8, 180);
        };

        prevBtn.setOnAction(e -> {
            if (index[0] > 0) {
                index[0]--;
                render.run();
            }
        });
        nextBtn.setOnAction(e -> {
            if (index[0] < questions.size() - 1) {
                index[0]++;
                render.run();
            }
        });

        render.run();
        root.getChildren().addAll(header, qHost, footer);

        Scene scene = new Scene(root);
        String cssPath = ctx.isDarkMode() ? "/css/eduva-dark.css" : "/css/eduva-theme.css";
        scene.getStylesheets().add(InteractivePracticeDialog.class.getResource(cssPath).toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }
}
