package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Course;
import com.adaptivelearning.model.Enrollment;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.StatusBadgeCell;
import com.adaptivelearning.ui.UiAnimations;
import com.adaptivelearning.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Courses & Enrollments screen adapting to Admin (FR-04), Teacher (FR-03), and Student roles.
 */
public class CoursesView extends HBox {
    private final AppContext ctx;
    private final TableView<Course> courseTable = new TableView<>();
    private final Label statusBanner = new Label();

    // Teacher form controls
    private final TextField codeField = new TextField();
    private final TextField titleField = new TextField();
    private final TextArea descArea = new TextArea();
    private final Label formError = new Label();
    private Course editingCourse = null;

    // Admin enrollment controls
    private final ComboBox<User> studentCombo = new ComboBox<>();
    private final TableView<Enrollment> enrollmentTable = new TableView<>();

    public CoursesView(AppContext ctx) {
        this.ctx = ctx;
        setSpacing(18);

        VBox leftCard = buildCourseListCard();
        HBox.setHgrow(leftCard, Priority.ALWAYS);
        getChildren().add(leftCard);

        Role role = ctx.getCurrentUser().getRole();
        if (role == Role.TEACHER) {
            VBox teacherForm = buildTeacherCourseForm();
            teacherForm.setPrefWidth(360);
            getChildren().add(teacherForm);
        } else if (role == Role.ADMIN) {
            VBox enrollPanel = buildAdminEnrollmentPanel();
            enrollPanel.setPrefWidth(420);
            getChildren().add(enrollPanel);
        }

        refreshCourses();
    }

    private VBox buildCourseListCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(ctx.getCurrentUser().getRole() == Role.STUDENT ? "My Enrolled Courses" : "Courses");
        title.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer);

        if (ctx.getCurrentUser().getRole() == Role.TEACHER) {
            Button newBtn = new Button("+ New Course");
            newBtn.getStyleClass().add("btn-primary");
            newBtn.setOnAction(e -> clearCourseForm());

            Button archiveBtn = new Button("Archive / Restore");
            archiveBtn.getStyleClass().add("btn-danger");
            archiveBtn.setOnAction(e -> toggleArchive());
            header.getChildren().addAll(newBtn, archiveBtn);
        }

        statusBanner.setMaxWidth(Double.MAX_VALUE);
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        courseTable.setPlaceholder(new Label("No courses found."));
        courseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(courseTable, Priority.ALWAYS);

        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        TableColumn<Course, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        TableColumn<Course, String> teacherCol = new TableColumn<>("Teacher");
        teacherCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTeacherName()));
        TableColumn<Course, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isArchived() ? "Archived" : "Active"));
        statusCol.setCellFactory(StatusBadgeCell.forStatus());
        courseTable.getColumns().setAll(List.of(codeCol, titleCol, teacherCol, statusCol));

        courseTable.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel == null) return;
            if (ctx.getCurrentUser().getRole() == Role.TEACHER) {
                populateCourseForm(sel);
            } else if (ctx.getCurrentUser().getRole() == Role.ADMIN) {
                refreshEnrollments(sel.getId());
            }
        });

        card.getChildren().addAll(header, statusBanner, courseTable);
        return card;
    }

    private VBox buildTeacherCourseForm() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("Create / Edit Course (FR-03)");
        title.getStyleClass().add("section-title");

        codeField.setPromptText("e.g. CS202");
        titleField.setPromptText("e.g. Data Structures");
        descArea.setPromptText("Short course description...");
        descArea.setPrefRowCount(4);
        descArea.setWrapText(true);

        formError.getStyleClass().add("field-error");
        formError.setWrapText(true);
        formError.setVisible(false);
        formError.setManaged(false);

        Button saveBtn = new Button("Save Course");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> saveCourse());

        Button resetBtn = new Button("Reset");
        resetBtn.getStyleClass().add("btn-secondary");
        resetBtn.setMaxWidth(Double.MAX_VALUE);
        resetBtn.setOnAction(e -> clearCourseForm());

        card.getChildren().addAll(
                title,
                new Label("Course Code"), codeField,
                new Label("Course Title"), titleField,
                new Label("Description"), descArea,
                formError,
                saveBtn, resetBtn
        );
        return card;
    }

    private VBox buildAdminEnrollmentPanel() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        Label title = new Label("Manage Student Enrollments (FR-04)");
        title.getStyleClass().add("section-title");
        Label hint = new Label("Select a course on the left, then enroll or remove students.");
        hint.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        List<User> students = ctx.getUserService().listStudents(ctx.getCurrentUser());
        studentCombo.setItems(FXCollections.observableArrayList(students));
        studentCombo.setPromptText("Select student...");
        studentCombo.setMaxWidth(Double.MAX_VALUE);

        Button enrollBtn = new Button("Enroll");
        enrollBtn.getStyleClass().add("btn-primary");
        enrollBtn.setOnAction(e -> enrollSelectedStudent());

        HBox enrollRow = new HBox(8, studentCombo, enrollBtn);
        HBox.setHgrow(studentCombo, Priority.ALWAYS);

        enrollmentTable.setPlaceholder(new Label("Select a course to view enrolled students."));
        enrollmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(enrollmentTable, Priority.ALWAYS);

        TableColumn<Enrollment, String> stCol = new TableColumn<>("Student");
        stCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        TableColumn<Enrollment, String> dtCol = new TableColumn<>("Enrolled");
        dtCol.setCellValueFactory(c -> new SimpleStringProperty(ValidationUtil.formatDateTime(c.getValue().getEnrolledAt())));
        enrollmentTable.getColumns().setAll(List.of(stCol, dtCol));

        Button removeBtn = new Button("Remove Selected Student");
        removeBtn.getStyleClass().add("btn-danger");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> removeSelectedEnrollment());

        card.getChildren().addAll(title, hint, enrollRow, enrollmentTable, removeBtn);
        return card;
    }

    private void populateCourseForm(Course c) {
        editingCourse = c;
        codeField.setText(c.getCode());
        titleField.setText(c.getTitle());
        descArea.setText(c.getDescription());
        formError.setVisible(false);
        formError.setManaged(false);
    }

    private void clearCourseForm() {
        editingCourse = null;
        courseTable.getSelectionModel().clearSelection();
        codeField.clear();
        titleField.clear();
        descArea.clear();
        codeField.getStyleClass().remove("input-error");
        titleField.getStyleClass().remove("input-error");
        formError.setVisible(false);
        formError.setManaged(false);
    }

    private void saveCourse() {
        codeField.getStyleClass().remove("input-error");
        titleField.getStyleClass().remove("input-error");
        formError.setVisible(false);
        formError.setManaged(false);
        try {
            if (editingCourse == null) {
                ctx.getCourseService().createCourse(ctx.getCurrentUser(),
                        codeField.getText(), titleField.getText(), descArea.getText());
                showBanner("Course created successfully.", true);
            } else {
                ctx.getCourseService().updateCourse(ctx.getCurrentUser(),
                        editingCourse.getId(), codeField.getText(), titleField.getText(), descArea.getText());
                showBanner("Course updated successfully.", true);
            }
            clearCourseForm();
            refreshCourses();
        } catch (ValidationException ex) {
            if (ex.getFieldErrors().containsKey("code")) codeField.getStyleClass().add("input-error");
            if (ex.getFieldErrors().containsKey("title")) titleField.getStyleClass().add("input-error");
            formError.setText(String.join("\n", ex.getFieldErrors().values()));
            formError.setVisible(true);
            formError.setManaged(true);
            UiAnimations.shake(formError);
        } catch (AppException ex) {
            formError.setText(ex.getMessage());
            formError.setVisible(true);
            formError.setManaged(true);
        }
    }

    private void toggleArchive() {
        Course sel = courseTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogUtil.showInfo("Select Course", "Please select a course first.");
            return;
        }
        boolean target = !sel.isArchived();
        String verb = target ? "archive" : "restore";
        if (!DialogUtil.confirm("Confirm " + verb, "Are you sure you want to " + verb + " " + sel.getCode() + "?",
                target ? "Archived courses are hidden from students (FR-03)." : "The course will become visible to enrolled students again.")) {
            return;
        }
        try {
            ctx.getCourseService().setCourseArchived(ctx.getCurrentUser(), sel.getId(), target);
            showBanner("Course " + sel.getCode() + (target ? " archived." : " restored."), true);
            refreshCourses();
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void enrollSelectedStudent() {
        Course course = courseTable.getSelectionModel().getSelectedItem();
        User student = studentCombo.getValue();
        if (course == null || student == null) {
            showBanner("Select both a course and a student to enroll.", false);
            return;
        }
        try {
            ctx.getEnrollmentService().enrollStudent(ctx.getCurrentUser(), student.getId(), course.getId());
            showBanner("Enrolled " + student.getFullName() + " in " + course.getCode() + ".", true);
            refreshEnrollments(course.getId());
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void removeSelectedEnrollment() {
        Enrollment sel = enrollmentTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogUtil.showInfo("Select Enrollment", "Please select an enrolled student to remove.");
            return;
        }
        if (!DialogUtil.confirm("Confirm Removal", "Remove " + sel.getStudentName() + " from " + sel.getCourseCode() + "?",
                "The student will no longer see quizzes for this course.")) {
            return;
        }
        try {
            ctx.getEnrollmentService().removeEnrollment(ctx.getCurrentUser(), sel.getStudentId(), sel.getCourseId());
            showBanner("Removed " + sel.getStudentName() + " from " + sel.getCourseCode() + ".", true);
            refreshEnrollments(sel.getCourseId());
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void refreshCourses() {
        List<Course> list = ctx.getCourseService().getVisibleCourses(ctx.getCurrentUser());
        courseTable.setItems(FXCollections.observableArrayList(list));
        if (ctx.getCurrentUser().getRole() == Role.ADMIN && !list.isEmpty() && courseTable.getSelectionModel().isEmpty()) {
            courseTable.getSelectionModel().selectFirst();
        }
    }

    private void refreshEnrollments(Long courseId) {
        enrollmentTable.setItems(FXCollections.observableArrayList(
                ctx.getEnrollmentService().listByCourse(ctx.getCurrentUser(), courseId)));
    }

    private void showBanner(String msg, boolean success) {
        statusBanner.getStyleClass().setAll(success ? "banner-success" : "banner-error");
        statusBanner.setText(msg);
        statusBanner.setVisible(true);
        statusBanner.setManaged(true);
        if (success) UiAnimations.fadeSlideIn(statusBanner, 6, 180);
        else UiAnimations.shake(statusBanner);
    }
}
