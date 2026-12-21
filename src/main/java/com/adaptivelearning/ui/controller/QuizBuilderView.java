package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Course;
import com.adaptivelearning.model.Quiz;
import com.adaptivelearning.model.QuizStatus;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.IconFactory;
import com.adaptivelearning.ui.QuizPreviewDialog;
import com.adaptivelearning.ui.StatusBadgeCell;
import com.adaptivelearning.ui.UiAnimations;
import org.kordamp.ikonli.feather.Feather;
import com.adaptivelearning.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Teacher Quiz Builder with live auto-calculated total marks, schedule rules (BR-04, BR-05),
 * and confirmation-gated publishing (UC-06, FR-08, FR-09, FR-18).
 */
public class QuizBuilderView extends HBox {
    private final AppContext ctx;
    private final TableView<Quiz> quizTable = new TableView<>();
    private final Label statusBanner = new Label();

    private final ComboBox<Course> courseCombo = new ComboBox<>();
    private final TextField titleField = new TextField();
    private final TextField timeLimitField = new TextField("20");
    private final TextField openField = new TextField();
    private final TextField closeField = new TextField();
    private final Label totalMarksPill = new Label("Total Marks: 0.0");
    private final VBox questionCheckList = new VBox(6);
    private final Map<Long, CheckBox> questionChecks = new LinkedHashMap<>();
    private final Map<Long, Question> questionById = new LinkedHashMap<>();
    private final Label formError = new Label();
    private final Button saveBtn = new Button("Save Draft");
    private final Button publishBtn = new Button("Publish Quiz");

    private Quiz editingQuiz = null;

    public QuizBuilderView(AppContext ctx) {
        this.ctx = ctx;
        setSpacing(18);

        List<Course> courses = ctx.getCourseService().getVisibleCourses(ctx.getCurrentUser());
        courseCombo.setItems(FXCollections.observableArrayList(courses));
        if (!courses.isEmpty()) {
            courseCombo.setValue(courses.get(0));
        }

        VBox leftCard = buildQuizListCard();
        ScrollPane rightCard = buildEditorCard();
        leftCard.setPrefWidth(420);
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        getChildren().addAll(leftCard, rightCard);
        resetForm();
        refreshQuizzes();
    }

    private VBox buildQuizListCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("My Quizzes");
        title.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button newBtn = new Button("+ New Quiz");
        newBtn.getStyleClass().add("btn-primary");
        newBtn.setOnAction(e -> resetForm());
        header.getChildren().addAll(title, spacer, newBtn);

        statusBanner.setMaxWidth(Double.MAX_VALUE);
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        quizTable.setPlaceholder(new Label("No quizzes yet — create one on the right."));
        quizTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(quizTable, Priority.ALWAYS);

        TableColumn<Quiz, String> cCol = new TableColumn<>("Course");
        cCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode()));
        TableColumn<Quiz, String> tCol = new TableColumn<>("Title");
        tCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        TableColumn<Quiz, String> sCol = new TableColumn<>("Status");
        sCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEffectiveStatus(LocalDateTime.now()).name()));
        sCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<Quiz, String> mCol = new TableColumn<>("Marks");
        mCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().getTotalMarks())));
        quizTable.getColumns().setAll(List.of(cCol, tCol, sCol, mCol));

        quizTable.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                loadQuizIntoForm(sel);
            }
        });

        Button cloneBtn = new Button("Clone as Draft");
        cloneBtn.setGraphic(IconFactory.of(Feather.COPY, 14));
        cloneBtn.setGraphicTextGap(6);
        cloneBtn.getStyleClass().add("btn-secondary");
        cloneBtn.setMaxWidth(Double.MAX_VALUE);
        UiAnimations.addPressScale(cloneBtn);
        cloneBtn.setOnAction(e -> cloneSelectedQuiz());

        Button delBtn = new Button("Delete Draft");
        delBtn.setGraphic(IconFactory.of(Feather.TRASH_2, 14));
        delBtn.setGraphicTextGap(6);
        delBtn.getStyleClass().add("btn-danger");
        delBtn.setMaxWidth(Double.MAX_VALUE);
        UiAnimations.addPressScale(delBtn);
        delBtn.setOnAction(e -> deleteSelectedDraft());

        HBox listActions = new HBox(8, cloneBtn, delBtn);
        HBox.setHgrow(cloneBtn, Priority.ALWAYS);
        HBox.setHgrow(delBtn, Priority.ALWAYS);

        card.getChildren().addAll(header, statusBanner, quizTable, listActions);
        return card;
    }

    private ScrollPane buildEditorCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Quiz Settings & Questions");
        title.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        totalMarksPill.getStyleClass().add("badge-info");
        totalMarksPill.setStyle("-fx-font-size: 13px; -fx-padding: 6 14 6 14;");
        topRow.getChildren().addAll(title, spacer, totalMarksPill);

        courseCombo.setMaxWidth(Double.MAX_VALUE);
        courseCombo.setOnAction(e -> loadCourseQuestions(List.of()));

        titleField.setPromptText("e.g. Midterm Assessment");
        timeLimitField.setPromptText("1 to 180");
        openField.setPromptText("yyyy-MM-dd HH:mm");
        closeField.setPromptText("yyyy-MM-dd HH:mm");

        HBox row1 = new HBox(10,
                labeled("Quiz Title", titleField, true),
                labeled("Time Limit (1–180 min)", timeLimitField, false));
        HBox row2 = new HBox(10,
                labeled("Open Date (yyyy-MM-dd HH:mm)", openField, true),
                labeled("Close Date (yyyy-MM-dd HH:mm)", closeField, true));

        Label qLbl = new Label("Select Questions from Course Bank (Total marks calculated automatically — FR-08)");
        qLbl.setStyle("-fx-font-weight: bold;");

        ScrollPane qScroll = new ScrollPane(questionCheckList);
        qScroll.setFitToWidth(true);
        qScroll.setPrefHeight(240);
        qScroll.getStyleClass().add("surface-inset");

        formError.getStyleClass().add("field-error");
        formError.setWrapText(true);
        formError.setVisible(false);
        formError.setManaged(false);

        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> saveDraft());
        publishBtn.getStyleClass().add("btn-success");
        publishBtn.setOnAction(e -> publishQuiz());

        Button previewBtn = new Button("Preview as Student");
        previewBtn.setGraphic(IconFactory.of(Feather.EYE, 14));
        previewBtn.setGraphicTextGap(6);
        previewBtn.getStyleClass().add("btn-secondary");
        UiAnimations.addPressScale(previewBtn);
        previewBtn.setOnAction(e -> {
            hideFormError();
            try {
                Quiz preview = editingQuiz != null && editingQuiz.getStatus() != QuizStatus.DRAFT
                        ? editingQuiz
                        : buildQuizFromForm();
                QuizPreviewDialog.show(ctx, preview);
            } catch (ValidationException ex) {
                highlightValidationFields(ex);
                showFormError(String.join("\n", ex.getFieldErrors().values()));
            }
        });

        HBox actions = new HBox(10, saveBtn, publishBtn, previewBtn);

        card.getChildren().addAll(
                topRow,
                new Label("Course"), courseCombo,
                row1, row2,
                qLbl, qScroll,
                formError,
                actions
        );

        ScrollPane sp = new ScrollPane(card);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private VBox labeled(String text, Control field, boolean grow) {
        VBox box = new VBox(4, new Label(text), field);
        if (grow) {
            HBox.setHgrow(box, Priority.ALWAYS);
        }
        return box;
    }

    private void loadCourseQuestions(List<Long> preselectedIds) {
        questionCheckList.getChildren().clear();
        questionChecks.clear();
        questionById.clear();

        Course course = courseCombo.getValue();
        if (course == null) return;

        List<Question> bank = ctx.getQuestionBankService()
                .searchQuestions(ctx.getCurrentUser(), course.getId(), null, null, null, null);
        if (bank.isEmpty()) {
            questionCheckList.getChildren().add(new Label("No questions in this course yet. Add some in Question Bank first."));
        } else {
            for (Question q : bank) {
                CheckBox cb = new CheckBox(String.format("[%s · %.1f pts · %s] %s",
                        q.getType().getDisplayName(), q.getMarks(), q.getTopic(), q.getText()));
                cb.setWrapText(true);
                cb.setSelected(preselectedIds.contains(q.getId()));
                cb.selectedProperty().addListener((o, ov, nv) -> updateTotalMarks());
                questionChecks.put(q.getId(), cb);
                questionById.put(q.getId(), q);
                questionCheckList.getChildren().add(cb);
            }
        }
        updateTotalMarks();
    }

    private void updateTotalMarks() {
        double sum = 0.0;
        int count = 0;
        for (Map.Entry<Long, CheckBox> entry : questionChecks.entrySet()) {
            if (entry.getValue().isSelected()) {
                sum += questionById.get(entry.getKey()).getMarks();
                count++;
            }
        }
        totalMarksPill.setText(String.format("%d Questions · Total Marks: %.1f", count, sum));
    }

    private void loadQuizIntoForm(Quiz quiz) {
        editingQuiz = quiz;
        courseCombo.getItems().stream()
                .filter(c -> c.getId().equals(quiz.getCourseId()))
                .findFirst().ifPresent(courseCombo::setValue);
        titleField.setText(quiz.getTitle());
        timeLimitField.setText(String.valueOf(quiz.getTimeLimitMinutes()));
        openField.setText(ValidationUtil.formatDateTime(quiz.getOpenAt()));
        closeField.setText(ValidationUtil.formatDateTime(quiz.getCloseAt()));

        List<Long> selectedIds = quiz.getQuestions().stream().map(Question::getId).toList();
        loadCourseQuestions(selectedIds);

        boolean locked = quiz.getStatus() != QuizStatus.DRAFT;
        setEditorLocked(locked);
        hideFormError();
    }

    private void resetForm() {
        editingQuiz = null;
        quizTable.getSelectionModel().clearSelection();
        titleField.clear();
        timeLimitField.setText("20");
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        openField.setText(ValidationUtil.formatDateTime(now));
        closeField.setText(ValidationUtil.formatDateTime(now.plusDays(7)));
        loadCourseQuestions(List.of());
        setEditorLocked(false);
        hideFormError();
    }

    private void setEditorLocked(boolean locked) {
        courseCombo.setDisable(locked);
        titleField.setDisable(locked);
        timeLimitField.setDisable(locked);
        openField.setDisable(locked);
        closeField.setDisable(locked);
        questionChecks.values().forEach(cb -> cb.setDisable(locked));
        saveBtn.setDisable(locked);
        publishBtn.setDisable(locked);
    }

    private Quiz buildQuizFromForm() {
        Course course = courseCombo.getValue();
        if (course == null) {
            throw new ValidationException("course", "Please select a course.");
        }
        int minutes;
        try {
            minutes = Integer.parseInt(timeLimitField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("timeLimit", "Time limit must be an integer between 1 and 180.");
        }
        LocalDateTime openAt;
        LocalDateTime closeAt;
        try {
            openAt = ValidationUtil.parseDateTime(openField.getText());
            closeAt = ValidationUtil.parseDateTime(closeField.getText());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("dates", "Use date format yyyy-MM-dd HH:mm (e.g. 2026-12-25 09:00).");
        }

        List<Question> selected = new ArrayList<>();
        for (Map.Entry<Long, CheckBox> entry : questionChecks.entrySet()) {
            if (entry.getValue().isSelected()) {
                selected.add(questionById.get(entry.getKey()));
            }
        }

        Quiz quiz = new Quiz(
                editingQuiz != null ? editingQuiz.getId() : null,
                course.getId(),
                titleField.getText(),
                minutes,
                openAt,
                closeAt,
                QuizStatus.DRAFT
        );
        quiz.setQuestions(selected);
        return quiz;
    }

    private void saveDraft() {
        hideFormError();
        try {
            Quiz saved = ctx.getQuizService().saveDraftQuiz(ctx.getCurrentUser(), buildQuizFromForm());
            editingQuiz = saved;
            showBanner("Draft quiz '" + saved.getTitle() + "' saved.", true);
            refreshQuizzes();
        } catch (ValidationException ex) {
            highlightValidationFields(ex);
            showFormError(String.join("\n", ex.getFieldErrors().values()));
        } catch (AppException ex) {
            showFormError(ex.getMessage());
        }
    }

    private void publishQuiz() {
        hideFormError();
        try {
            Quiz draft = ctx.getQuizService().saveDraftQuiz(ctx.getCurrentUser(), buildQuizFromForm());
            editingQuiz = draft;

            if (!DialogUtil.confirm("Confirm Publish (FR-18)",
                    "Publish quiz '" + draft.getTitle() + "'?",
                    "Once published, questions cannot be changed (FR-09). Students enrolled in this course will be able to attempt it during its open window.")) {
                refreshQuizzes();
                return;
            }
            Quiz published = ctx.getQuizService().publishQuiz(ctx.getCurrentUser(), draft.getId());
            showBanner("Quiz '" + published.getTitle() + "' published successfully!", true);
            loadQuizIntoForm(published);
            refreshQuizzes();
        } catch (ValidationException ex) {
            highlightValidationFields(ex);
            showFormError(String.join("\n", ex.getFieldErrors().values()));
        } catch (AppException ex) {
            showFormError(ex.getMessage());
        }
    }

    private void cloneSelectedQuiz() {
        Quiz sel = quizTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogUtil.showInfo("Select Quiz", "Please select a quiz to clone as a new draft.");
            return;
        }
        try {
            Quiz cloned = ctx.getQuizService().cloneQuizAsDraft(ctx.getCurrentUser(), sel.getId());
            showBanner("Cloned '" + sel.getTitle() + "' as new draft: " + cloned.getTitle(), true);
            refreshQuizzes();
            loadQuizIntoForm(cloned);
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void deleteSelectedDraft() {
        Quiz sel = quizTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogUtil.showInfo("Select Quiz", "Select a draft quiz to delete.");
            return;
        }
        if (!DialogUtil.confirm("Confirm Delete (FR-18)", "Delete draft quiz '" + sel.getTitle() + "'?",
                "This cannot be undone.")) {
            return;
        }
        try {
            ctx.getQuizService().deleteDraftQuiz(ctx.getCurrentUser(), sel.getId());
            showBanner("Draft quiz deleted.", true);
            resetForm();
            refreshQuizzes();
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void refreshQuizzes() {
        quizTable.setItems(FXCollections.observableArrayList(
                ctx.getQuizService().listTeacherQuizzes(ctx.getCurrentUser())));
    }

    private void showFormError(String msg) {
        formError.setText(msg);
        formError.setVisible(true);
        formError.setManaged(true);
        UiAnimations.shake(formError);
    }

    private void highlightValidationFields(ValidationException ex) {
        if (ex.getFieldErrors().containsKey("title")) titleField.getStyleClass().add("input-error");
        if (ex.getFieldErrors().containsKey("timeLimit")) timeLimitField.getStyleClass().add("input-error");
        if (ex.getFieldErrors().containsKey("openAt") || ex.getFieldErrors().containsKey("dates")) openField.getStyleClass().add("input-error");
        if (ex.getFieldErrors().containsKey("closeAt") || ex.getFieldErrors().containsKey("dates")) closeField.getStyleClass().add("input-error");
    }

    private void hideFormError() {
        titleField.getStyleClass().remove("input-error");
        timeLimitField.getStyleClass().remove("input-error");
        openField.getStyleClass().remove("input-error");
        closeField.getStyleClass().remove("input-error");
        formError.setVisible(false);
        formError.setManaged(false);
    }

    private void showBanner(String msg, boolean success) {
        statusBanner.getStyleClass().setAll(success ? "banner-success" : "banner-error");
        statusBanner.setText(msg);
        statusBanner.setVisible(true);
        statusBanner.setManaged(true);
        UiAnimations.fadeSlideIn(statusBanner, 6, 180);
    }
}
