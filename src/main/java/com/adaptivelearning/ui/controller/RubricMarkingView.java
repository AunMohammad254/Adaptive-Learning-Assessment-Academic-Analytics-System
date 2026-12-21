package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.model.PendingMarkingItem;
import com.adaptivelearning.model.RubricCriterion;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.UiAnimations;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Teacher Rubric Marking screen for written short answers (UC-09, FR-13, FR-14, BR-08).
 */
public class RubricMarkingView extends HBox {
    private final AppContext ctx;
    private final TableView<PendingMarkingItem> queueTable = new TableView<>();
    private final Label statusBanner = new Label();

    private final Label questionLabel = new Label("Select a pending answer on the left.");
    private final TextArea studentAnswerArea = new TextArea();
    private final VBox rubricBox = new VBox(8);
    private final List<TextField> criterionFields = new ArrayList<>();
    private final TextField totalMarksField = new TextField();
    private final TextArea feedbackArea = new TextArea();
    private final Label formError = new Label();
    private final Button saveBtn = new Button("Save Marks & Feedback");

    private PendingMarkingItem selectedItem = null;

    public RubricMarkingView(AppContext ctx) {
        this.ctx = ctx;
        setSpacing(18);

        VBox leftCard = buildQueueCard();
        ScrollPane rightCard = buildMarkingCard();
        leftCard.setPrefWidth(390);
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        getChildren().addAll(leftCard, rightCard);
        refreshQueue();
    }

    private VBox buildQueueCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        Label title = new Label("Short Answers Waiting for Teacher (FR-13)");
        title.getStyleClass().add("section-title");

        statusBanner.setMaxWidth(Double.MAX_VALUE);
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        queueTable.setPlaceholder(new Label("All caught up! No short answers are waiting for marking."));
        queueTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(queueTable, Priority.ALWAYS);

        TableColumn<PendingMarkingItem, String> stCol = new TableColumn<>("Student");
        stCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        TableColumn<PendingMarkingItem, String> qzCol = new TableColumn<>("Quiz");
        qzCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode() + " · " + c.getValue().getQuizTitle()));
        TableColumn<PendingMarkingItem, String> maxCol = new TableColumn<>("Max");
        maxCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().getQuestion().getMarks())));
        queueTable.getColumns().setAll(List.of(stCol, qzCol, maxCol));

        queueTable.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> loadItem(sel));

        card.getChildren().addAll(title, statusBanner, queueTable);
        return card;
    }

    private ScrollPane buildMarkingCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        Label title = new Label("Rubric Evaluation");
        title.getStyleClass().add("section-title");

        questionLabel.setWrapText(true);
        questionLabel.getStyleClass().add("surface-inset");
        questionLabel.setStyle("-fx-font-weight: bold;");
        questionLabel.setMaxWidth(Double.MAX_VALUE);

        studentAnswerArea.setEditable(false);
        studentAnswerArea.setWrapText(true);
        studentAnswerArea.setPrefRowCount(5);

        Label rubricTitle = new Label("Rubric Criteria (BR-08: 0 ≤ marks ≤ max)");
        rubricTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #294978;");

        totalMarksField.setPromptText("Total marks awarded");
        feedbackArea.setPromptText("Write constructive feedback for the student...");
        feedbackArea.setPrefRowCount(3);
        feedbackArea.setWrapText(true);

        formError.getStyleClass().add("field-error");
        formError.setWrapText(true);
        formError.setVisible(false);
        formError.setManaged(false);

        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setDisable(true);
        UiAnimations.addPressScale(saveBtn);
        saveBtn.setOnAction(e -> saveMarks());

        card.getChildren().addAll(
                title, questionLabel,
                new Label("Student's Written Answer"), studentAnswerArea,
                rubricTitle, rubricBox,
                new Label("Total Marks Awarded"), totalMarksField,
                new Label("Teacher Feedback"), feedbackArea,
                formError,
                saveBtn
        );

        ScrollPane sp = new ScrollPane(card);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private void loadItem(PendingMarkingItem item) {
        selectedItem = item;
        rubricBox.getChildren().clear();
        criterionFields.clear();
        formError.setVisible(false);
        formError.setManaged(false);

        if (item == null) {
            questionLabel.setText("Select a pending answer on the left.");
            studentAnswerArea.clear();
            totalMarksField.clear();
            feedbackArea.clear();
            saveBtn.setDisable(true);
            return;
        }

        questionLabel.setText(String.format("[%s · Max %.1f pts] %s",
                item.getQuestion().getTopic(), item.getQuestion().getMarks(), item.getQuestion().getText()));
        String ansText = item.getAnswer().getStudentAnswer();
        studentAnswerArea.setText(ansText == null || ansText.isBlank() ? "(No answer written)" : ansText);
        feedbackArea.clear();

        List<RubricCriterion> criteria = item.getQuestion().getRubric().getCriteria();
        for (RubricCriterion c : criteria) {
            Label cLbl = new Label(c.getDescription() + " (Max " + c.getMaxMarks() + ")");
            cLbl.setWrapText(true);
            HBox.setHgrow(cLbl, Priority.ALWAYS);

            TextField scoreField = new TextField("0");
            scoreField.setPrefWidth(75);
            scoreField.textProperty().addListener((o, ov, nv) -> recomputeTotalFromCriteria());

            criterionFields.add(scoreField);
            HBox row = new HBox(10, cLbl, scoreField);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("surface-inset");
            rubricBox.getChildren().add(row);
        }

        totalMarksField.setText("0");
        saveBtn.setDisable(false);
    }

    private void recomputeTotalFromCriteria() {
        double sum = 0.0;
        for (TextField tf : criterionFields) {
            try {
                sum += Double.parseDouble(tf.getText().trim());
            } catch (NumberFormatException ignored) {
                return;
            }
        }
        totalMarksField.setText(String.format("%.2f", sum));
    }

    private void saveMarks() {
        if (selectedItem == null) return;
        formError.setVisible(false);
        formError.setManaged(false);
        criterionFields.forEach(tf -> tf.getStyleClass().remove("input-error"));

        List<RubricCriterion> criteria = selectedItem.getQuestion().getRubric().getCriteria();
        for (int i = 0; i < Math.min(criteria.size(), criterionFields.size()); i++) {
            RubricCriterion c = criteria.get(i);
            TextField tf = criterionFields.get(i);
            double val;
            try {
                val = Double.parseDouble(tf.getText().trim());
            } catch (NumberFormatException ex) {
                tf.getStyleClass().add("input-error");
                showFormError("Criterion " + (i + 1) + " must be a valid number.");
                return;
            }
            if (val < 0.0 || val > c.getMaxMarks() + 0.0001) {
                tf.getStyleClass().add("input-error");
                showFormError(String.format("BR-08: Criterion %d ('%s') must be between 0 and %.2f.",
                        i + 1, c.getDescription(), c.getMaxMarks()));
                return;
            }
        }

        double awarded;
        try {
            awarded = Double.parseDouble(totalMarksField.getText().trim());
        } catch (NumberFormatException ex) {
            totalMarksField.getStyleClass().add("input-error");
            showFormError("Total marks must be a valid number.");
            return;
        }
        totalMarksField.getStyleClass().remove("input-error");

        try {
            ctx.getRubricMarkingService().markShortAnswer(
                    ctx.getCurrentUser(), selectedItem.getAnswer().getId(), awarded, feedbackArea.getText());
            statusBanner.getStyleClass().setAll("banner-success");
            statusBanner.setText("Saved marks (" + awarded + " / " + selectedItem.getQuestion().getMarks()
                    + ") for " + selectedItem.getStudentName() + ".");
            statusBanner.setVisible(true);
            statusBanner.setManaged(true);
            UiAnimations.fadeSlideIn(statusBanner, 6, 180);
            refreshQueue();
        } catch (AppException ex) {
            showFormError(ex.getMessage());
        }
    }

    private void refreshQueue() {
        List<PendingMarkingItem> pending = ctx.getRubricMarkingService().listPendingShortAnswers(ctx.getCurrentUser());
        queueTable.setItems(FXCollections.observableArrayList(pending));
        if (!pending.isEmpty()) {
            queueTable.getSelectionModel().selectFirst();
        } else {
            loadItem(null);
        }
    }

    private void showFormError(String msg) {
        formError.setText(msg);
        formError.setVisible(true);
        formError.setManaged(true);
        UiAnimations.shake(formError);
    }
}
