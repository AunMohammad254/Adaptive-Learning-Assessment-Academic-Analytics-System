package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.*;
import com.adaptivelearning.model.question.MCQQuestion;
import com.adaptivelearning.model.question.Question;
import com.adaptivelearning.model.question.ShortAnswerQuestion;
import com.adaptivelearning.model.question.TrueFalseQuestion;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.IconFactory;
import com.adaptivelearning.ui.StatusBadgeCell;
import com.adaptivelearning.ui.UiAnimations;
import org.kordamp.ikonli.feather.Feather;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Teacher Question Bank with search, multi-filter, sortable columns, dynamic type editor,
 * inline field validation (FR-06), and BR-09 published-quiz copy protection (UC-05, FR-05..07).
 */
public class QuestionBankView extends HBox {
    private final AppContext ctx;

    // Filter controls (FR-07)
    private final TextField searchField = new TextField();
    private final ComboBox<Course> courseFilter = new ComboBox<>();
    private final ComboBox<String> typeFilter = new ComboBox<>();
    private final ComboBox<String> topicFilter = new ComboBox<>();
    private final ComboBox<String> diffFilter = new ComboBox<>();

    private final TableView<Question> table = new TableView<>();
    private final Label statusBanner = new Label();

    // Dynamic editor controls
    private final ComboBox<Course> formCourse = new ComboBox<>();
    private final ComboBox<QuestionType> formType = new ComboBox<>();
    private final TextArea textArea = new TextArea();
    private final TextField topicField = new TextField();
    private final ComboBox<Difficulty> diffCombo = new ComboBox<>();
    private final TextField marksField = new TextField();
    private final VBox typeSpecificBox = new VBox(8);
    private final Label br09Banner = new Label("Used in a published quiz: Delete is blocked; Save creates a new copy (BR-09).");
    private final Label formError = new Label();

    // MCQ dynamic controls
    private final List<TextField> mcqOptionFields = new ArrayList<>();
    private final ToggleGroup mcqCorrectGroup = new ToggleGroup();
    private final List<RadioButton> mcqCorrectRadios = new ArrayList<>();

    // True/False dynamic controls
    private final ToggleGroup tfGroup = new ToggleGroup();
    private final RadioButton tfTrue = new RadioButton("True");
    private final RadioButton tfFalse = new RadioButton("False");

    // Short Answer rubric dynamic controls
    private final List<HBox> rubricRows = new ArrayList<>();
    private final VBox rubricListBox = new VBox(6);

    private Question editingQuestion = null;

    public QuestionBankView(AppContext ctx) {
        this.ctx = ctx;
        setSpacing(18);

        List<Course> teacherCourses = ctx.getCourseService().getVisibleCourses(ctx.getCurrentUser());
        courseFilter.setItems(FXCollections.observableArrayList(teacherCourses));
        formCourse.setItems(FXCollections.observableArrayList(teacherCourses));
        if (!teacherCourses.isEmpty()) {
            courseFilter.setValue(teacherCourses.get(0));
            formCourse.setValue(teacherCourses.get(0));
        }

        VBox leftCard = buildTableCard();
        ScrollPane rightScroll = buildEditorPane();
        HBox.setHgrow(leftCard, Priority.ALWAYS);
        rightScroll.setPrefWidth(410);
        rightScroll.setMinWidth(380);

        getChildren().addAll(leftCard, rightScroll);
        rebuildTypeSpecificControls(QuestionType.MCQ, null);
        refreshTopics();
        refreshTable();
    }

    private VBox buildTableCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        searchField.setPromptText("Search text or topic...");
        searchField.textProperty().addListener((o, ov, nv) -> refreshTable());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        courseFilter.setOnAction(e -> {
            refreshTopics();
            refreshTable();
        });

        typeFilter.setItems(FXCollections.observableArrayList("All Types", "MCQ", "TRUE_FALSE", "SHORT_ANSWER"));
        typeFilter.setValue("All Types");
        typeFilter.setOnAction(e -> refreshTable());

        topicFilter.setValue("All Topics");
        topicFilter.setOnAction(e -> refreshTable());

        diffFilter.setItems(FXCollections.observableArrayList("All Difficulties", "EASY", "MEDIUM", "HARD"));
        diffFilter.setValue("All Difficulties");
        diffFilter.setOnAction(e -> refreshTable());

        Button importBtn = new Button("Import CSV");
        importBtn.setGraphic(IconFactory.of(Feather.UPLOAD, 14));
        importBtn.setGraphicTextGap(6);
        importBtn.getStyleClass().add("btn-secondary");
        UiAnimations.addPressScale(importBtn);
        importBtn.setTooltip(new Tooltip("Format: Type,Topic,Difficulty,Marks,Text,OptionsOrCorrect,CorrectIndex"));
        importBtn.setOnAction(e -> importCsvQuestions());

        Button newBtn = new Button("Add Question");
        newBtn.setGraphic(IconFactory.of(Feather.PLUS, 14));
        newBtn.setGraphicTextGap(6);
        newBtn.getStyleClass().add("btn-primary");
        UiAnimations.addPressScale(newBtn);
        newBtn.setOnAction(e -> clearForm());

        HBox filterRow1 = new HBox(8, searchField, courseFilter, importBtn, newBtn);
        filterRow1.setAlignment(Pos.CENTER_LEFT);
        HBox filterRow2 = new HBox(8, typeFilter, topicFilter, diffFilter);
        filterRow2.setAlignment(Pos.CENTER_LEFT);

        statusBanner.setMaxWidth(Double.MAX_VALUE);
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        table.setPlaceholder(new Label("No questions match the current filters. Click '+ Add Question' to create one."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Sortable columns (FR-07)
        TableColumn<Question, String> textCol = new TableColumn<>("Question Text");
        textCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getText()));
        TableColumn<Question, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().getDisplayName()));
        typeCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<Question, String> topicCol = new TableColumn<>("Topic");
        topicCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTopic()));
        TableColumn<Question, String> diffCol = new TableColumn<>("Difficulty");
        diffCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDifficulty().name()));
        diffCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<Question, Number> marksCol = new TableColumn<>("Marks");
        marksCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getMarks()));

        table.getColumns().setAll(List.of(textCol, typeCol, topicCol, diffCol, marksCol));
        table.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                populateForm(sel);
            }
        });

        card.getChildren().addAll(filterRow1, filterRow2, statusBanner, table);
        return card;
    }

    private ScrollPane buildEditorPane() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("Question Editor");
        title.getStyleClass().add("section-title");

        br09Banner.getStyleClass().add("banner-warning");
        br09Banner.setWrapText(true);
        br09Banner.setMaxWidth(Double.MAX_VALUE);
        br09Banner.setVisible(false);
        br09Banner.setManaged(false);

        formCourse.setMaxWidth(Double.MAX_VALUE);
        formType.setItems(FXCollections.observableArrayList(QuestionType.values()));
        formType.setValue(QuestionType.MCQ);
        formType.setMaxWidth(Double.MAX_VALUE);
        formType.setOnAction(e -> rebuildTypeSpecificControls(formType.getValue(), null));

        textArea.setPromptText("Enter the question prompt...");
        textArea.setPrefRowCount(3);
        textArea.setWrapText(true);

        topicField.setPromptText("e.g. Inheritance, Normalization");
        diffCombo.setItems(FXCollections.observableArrayList(Difficulty.values()));
        diffCombo.setValue(Difficulty.MEDIUM);
        diffCombo.setMaxWidth(Double.MAX_VALUE);
        marksField.setPromptText("e.g. 2");
        marksField.setText("2");

        HBox metaRow = new HBox(8, diffCombo, marksField);
        HBox.setHgrow(diffCombo, Priority.ALWAYS);
        marksField.setPrefWidth(90);

        formError.getStyleClass().add("field-error");
        formError.setWrapText(true);
        formError.setVisible(false);
        formError.setManaged(false);

        Button saveBtn = new Button("Save Question");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> saveQuestion());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> deleteSelectedQuestion());

        HBox actions = new HBox(8, saveBtn, deleteBtn);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);

        card.getChildren().addAll(
                title, br09Banner,
                new Label("Course"), formCourse,
                new Label("Question Type"), formType,
                new Label("Question Text"), textArea,
                new Label("Topic"), topicField,
                new Label("Difficulty & Marks"), metaRow,
                typeSpecificBox,
                formError,
                actions
        );

        ScrollPane sp = new ScrollPane(card);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return sp;
    }

    private void rebuildTypeSpecificControls(QuestionType type, Question existing) {
        typeSpecificBox.getChildren().clear();
        mcqOptionFields.clear();
        mcqCorrectRadios.clear();
        mcqCorrectGroup.getToggles().clear();
        rubricRows.clear();
        rubricListBox.getChildren().clear();

        if (type == QuestionType.MCQ) {
            Label lbl = new Label("MCQ Options (2–6 options, select 1 correct — BR-01)");
            lbl.setStyle("-fx-font-weight: bold;");
            VBox optsBox = new VBox(6);
            Button addOptBtn = new Button("+ Add Option");
            addOptBtn.getStyleClass().add("btn-secondary");
            addOptBtn.setOnAction(e -> {
                if (mcqOptionFields.size() < 6) {
                    addMcqOptionRow(optsBox, "", false);
                }
            });

            if (existing instanceof MCQQuestion mcq && !mcq.getOptions().isEmpty()) {
                for (int i = 0; i < mcq.getOptions().size(); i++) {
                    addMcqOptionRow(optsBox, mcq.getOptions().get(i), i == mcq.getCorrectOptionIndex());
                }
            } else {
                addMcqOptionRow(optsBox, "", true);
                addMcqOptionRow(optsBox, "", false);
                addMcqOptionRow(optsBox, "", false);
                addMcqOptionRow(optsBox, "", false);
            }
            typeSpecificBox.getChildren().addAll(lbl, optsBox, addOptBtn);

        } else if (type == QuestionType.TRUE_FALSE) {
            Label lbl = new Label("Correct Answer (BR-02)");
            lbl.setStyle("-fx-font-weight: bold;");
            tfTrue.setToggleGroup(tfGroup);
            tfFalse.setToggleGroup(tfGroup);
            tfGroup.selectToggle(null);
            if (existing instanceof TrueFalseQuestion tf && tf.getCorrectAnswer() != null) {
                tfGroup.selectToggle(tf.getCorrectAnswer() ? tfTrue : tfFalse);
            }
            HBox row = new HBox(18, tfTrue, tfFalse);
            typeSpecificBox.getChildren().addAll(lbl, row);

        } else if (type == QuestionType.SHORT_ANSWER) {
            Label lbl = new Label("Rubric Criteria (Marks must sum to Question Marks — BR-03)");
            lbl.setStyle("-fx-font-weight: bold;");
            Button addCritBtn = new Button("+ Add Criterion");
            addCritBtn.getStyleClass().add("btn-secondary");
            addCritBtn.setOnAction(e -> addRubricRow("", "1"));

            if (existing instanceof ShortAnswerQuestion sa && !sa.getRubric().isEmpty()) {
                for (RubricCriterion c : sa.getRubric().getCriteria()) {
                    addRubricRow(c.getDescription(), String.valueOf(c.getMaxMarks()));
                }
            } else {
                addRubricRow("Core concept explanation", "3");
                addRubricRow("Supporting example", "2");
                if (editingQuestion == null) {
                    marksField.setText("5");
                }
            }
            typeSpecificBox.getChildren().addAll(lbl, rubricListBox, addCritBtn);
        }
    }

    private void addMcqOptionRow(VBox container, String value, boolean selected) {
        RadioButton rb = new RadioButton();
        rb.setToggleGroup(mcqCorrectGroup);
        rb.setSelected(selected);
        TextField tf = new TextField(value);
        tf.setPromptText("Option " + (mcqOptionFields.size() + 1));
        HBox.setHgrow(tf, Priority.ALWAYS);
        HBox row = new HBox(8, rb, tf);
        row.setAlignment(Pos.CENTER_LEFT);
        mcqCorrectRadios.add(rb);
        mcqOptionFields.add(tf);
        container.getChildren().add(row);
    }

    private void addRubricRow(String desc, String pts) {
        TextField descField = new TextField(desc);
        descField.setPromptText("Criterion description");
        HBox.setHgrow(descField, Priority.ALWAYS);
        TextField ptsField = new TextField(pts);
        ptsField.setPromptText("Pts");
        ptsField.setPrefWidth(65);
        Button rm = new Button("x");
        rm.getStyleClass().add("btn-danger");
        HBox row = new HBox(6, descField, ptsField, rm);
        row.setAlignment(Pos.CENTER_LEFT);
        rm.setOnAction(e -> {
            rubricRows.remove(row);
            rubricListBox.getChildren().remove(row);
        });
        rubricRows.add(row);
        rubricListBox.getChildren().add(row);
    }

    private void populateForm(Question q) {
        editingQuestion = q;
        formCourse.getItems().stream()
                .filter(c -> c.getId().equals(q.getCourseId()))
                .findFirst().ifPresent(formCourse::setValue);
        formType.setValue(q.getType());
        textArea.setText(q.getText());
        topicField.setText(q.getTopic());
        diffCombo.setValue(q.getDifficulty());
        marksField.setText(String.valueOf(q.getMarks()));
        rebuildTypeSpecificControls(q.getType(), q);

        boolean locked = ctx.getQuestionBankService().isUsedInPublishedQuiz(q.getId());
        br09Banner.setVisible(locked);
        br09Banner.setManaged(locked);
        hideFormError();
    }

    private void clearForm() {
        editingQuestion = null;
        table.getSelectionModel().clearSelection();
        textArea.clear();
        topicField.clear();
        marksField.setText("2");
        diffCombo.setValue(Difficulty.MEDIUM);
        formType.setValue(QuestionType.MCQ);
        rebuildTypeSpecificControls(QuestionType.MCQ, null);
        br09Banner.setVisible(false);
        br09Banner.setManaged(false);
        hideFormError();
    }

    private void saveQuestion() {
        hideFormError();
        try {
            Course course = formCourse.getValue();
            if (course == null) {
                showFormError("Please create or select a course first.");
                return;
            }
            double marks;
            try {
                marks = Double.parseDouble(marksField.getText().trim());
            } catch (NumberFormatException ex) {
                showFormError("Marks must be a valid positive number.");
                return;
            }

            Long id = editingQuestion != null ? editingQuestion.getId() : null;
            Question q;
            QuestionType type = formType.getValue();
            if (type == QuestionType.MCQ) {
                List<String> opts = new ArrayList<>();
                int correctIdx = -1;
                for (int i = 0; i < mcqOptionFields.size(); i++) {
                    String txt = mcqOptionFields.get(i).getText().trim();
                    if (!txt.isEmpty()) {
                        if (mcqCorrectRadios.get(i).isSelected()) {
                            correctIdx = opts.size();
                        }
                        opts.add(txt);
                    }
                }
                q = new MCQQuestion(id, course.getId(), textArea.getText(), topicField.getText(),
                        diffCombo.getValue(), marks, opts, correctIdx);
            } else if (type == QuestionType.TRUE_FALSE) {
                Boolean correct = tfTrue.isSelected() ? Boolean.TRUE : (tfFalse.isSelected() ? Boolean.FALSE : null);
                q = new TrueFalseQuestion(id, course.getId(), textArea.getText(), topicField.getText(),
                        diffCombo.getValue(), marks, correct);
            } else {
                List<RubricCriterion> criteria = new ArrayList<>();
                for (HBox row : rubricRows) {
                    TextField d = (TextField) row.getChildren().get(0);
                    TextField p = (TextField) row.getChildren().get(1);
                    double cPts;
                    try {
                        cPts = Double.parseDouble(p.getText().trim());
                    } catch (NumberFormatException ex) {
                        showFormError("Every rubric criterion must have numeric marks.");
                        return;
                    }
                    criteria.add(new RubricCriterion(d.getText().trim(), cPts));
                }
                q = new ShortAnswerQuestion(id, course.getId(), textArea.getText(), topicField.getText(),
                        diffCombo.getValue(), marks, new Rubric(criteria));
            }

            boolean wasPublished = id != null && ctx.getQuestionBankService().isUsedInPublishedQuiz(id);
            ctx.getQuestionBankService().saveQuestion(ctx.getCurrentUser(), q);
            showBanner(wasPublished
                    ? "Saved as a new copy because the original is used in a published quiz (BR-09)."
                    : "Question saved successfully.", true);
            clearForm();
            refreshTopics();
            refreshTable();
        } catch (ValidationException ex) {
            if (ex.getFieldErrors().containsKey("text")) textArea.getStyleClass().add("input-error");
            if (ex.getFieldErrors().containsKey("topic")) topicField.getStyleClass().add("input-error");
            if (ex.getFieldErrors().containsKey("marks")) marksField.getStyleClass().add("input-error");
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : ex.getFieldErrors().entrySet()) {
                if (!sb.isEmpty()) sb.append("\n");
                sb.append("• ").append(entry.getValue());
            }
            showFormError(sb.toString());
        } catch (AppException ex) {
            showFormError(ex.getMessage());
        }
    }

    private void importCsvQuestions() {
        Course course = courseFilter.getValue();
        if (course == null) {
            DialogUtil.showInfo("Select Course", "Please select a course before importing CSV questions.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import Questions from CSV (MCQ / TRUE_FALSE)");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File file = chooser.showOpenDialog(ctx.getPrimaryStage());
        if (file == null) return;
        try {
            int count = ctx.getQuestionBankService().importQuestionsFromCsv(
                    ctx.getCurrentUser(), course.getId(), file.toPath());
            showBanner("Imported " + count + " questions into " + course.getCode() + ".", true);
            refreshTopics();
            refreshTable();
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void deleteSelectedQuestion() {
        Question sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogUtil.showInfo("Select Question", "Please select a question from the table first.");
            return;
        }
        if (!DialogUtil.confirm("Confirm Delete (FR-18)", "Delete this question permanently?", sel.getText())) {
            return;
        }
        try {
            ctx.getQuestionBankService().deleteQuestion(ctx.getCurrentUser(), sel.getId());
            showBanner("Question deleted.", true);
            clearForm();
            refreshTopics();
            refreshTable();
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void refreshTopics() {
        Long cid = courseFilter.getValue() != null ? courseFilter.getValue().getId() : null;
        List<String> topics = new ArrayList<>();
        topics.add("All Topics");
        topics.addAll(ctx.getQuestionBankService().getDistinctTopics(ctx.getCurrentUser(), cid));
        String prev = topicFilter.getValue();
        topicFilter.setItems(FXCollections.observableArrayList(topics));
        topicFilter.setValue(topics.contains(prev) ? prev : "All Topics");
    }

    private void refreshTable() {
        Long cid = courseFilter.getValue() != null ? courseFilter.getValue().getId() : null;
        QuestionType type = "All Types".equals(typeFilter.getValue()) || typeFilter.getValue() == null
                ? null : QuestionType.valueOf(typeFilter.getValue());
        String topic = "All Topics".equals(topicFilter.getValue()) ? null : topicFilter.getValue();
        Difficulty diff = "All Difficulties".equals(diffFilter.getValue()) || diffFilter.getValue() == null
                ? null : Difficulty.valueOf(diffFilter.getValue());

        List<Question> results = ctx.getQuestionBankService()
                .searchQuestions(ctx.getCurrentUser(), cid, searchField.getText(), type, topic, diff);
        table.setItems(FXCollections.observableArrayList(results));
    }

    private void showFormError(String msg) {
        formError.setText(msg);
        formError.setVisible(true);
        formError.setManaged(true);
        UiAnimations.shake(formError);
    }

    private void hideFormError() {
        textArea.getStyleClass().remove("input-error");
        topicField.getStyleClass().remove("input-error");
        marksField.getStyleClass().remove("input-error");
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
