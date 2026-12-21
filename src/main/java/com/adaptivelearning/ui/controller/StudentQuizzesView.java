package com.adaptivelearning.ui.controller;

import com.adaptivelearning.model.Attempt;
import com.adaptivelearning.model.AttemptStatus;
import com.adaptivelearning.model.Quiz;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Student list of published quizzes in their enrolled courses (UC-07, FR-10, BR-06, BR-07).
 */
public class StudentQuizzesView extends VBox {
    private final AppContext ctx;
    private final MainShellView shell;
    private final TableView<Quiz> table = new TableView<>();
    private final Label statusBanner = new Label();

    public StudentQuizzesView(AppContext ctx, MainShellView shell) {
        this.ctx = ctx;
        this.shell = shell;
        setSpacing(14);
        getStyleClass().add("card");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Published Course Quizzes");
        title.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button startBtn = new Button("Start Selected Quiz");
        startBtn.getStyleClass().add("btn-primary");
        startBtn.setOnAction(e -> startSelectedQuiz());
        header.getChildren().addAll(title, spacer, startBtn);

        statusBanner.setMaxWidth(Double.MAX_VALUE);
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        table.setPlaceholder(new Label("No published quizzes are available for your enrolled courses yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Quiz, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode()));
        TableColumn<Quiz, String> titleCol = new TableColumn<>("Quiz Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        TableColumn<Quiz, String> timeCol = new TableColumn<>("Time Limit");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTimeLimitMinutes() + " min"));
        TableColumn<Quiz, String> windowCol = new TableColumn<>("Closes At");
        windowCol.setCellValueFactory(c -> new SimpleStringProperty(ValidationUtil.formatDateTime(c.getValue().getCloseAt())));
        TableColumn<Quiz, String> statusCol = new TableColumn<>("Availability");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(describeStatus(c.getValue())));
        statusCol.setCellFactory(StatusBadgeCell.forStatus());
        table.getColumns().setAll(List.of(courseCol, titleCol, timeCol, windowCol, statusCol));

        getChildren().addAll(header, statusBanner, table);
        refresh();
    }

    private String describeStatus(Quiz q) {
        Optional<Attempt> att = ctx.getQuizAttemptService().findStudentAttemptForQuiz(ctx.getCurrentUser(), q.getId());
        if (att.isPresent()) {
            Attempt a = att.get();
            if (a.getStatus() == AttemptStatus.GRADED) {
                return String.format("Completed (%.1f / %.1f)", a.getTotalScore(), a.getMaxScore());
            }
            return "Submitted — Pending Teacher Marking";
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(q.getOpenAt())) return "Upcoming";
        if (now.isAfter(q.getCloseAt())) return "Closed";
        return "Open Now";
    }

    private void startSelectedQuiz() {
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        Quiz sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogUtil.showInfo("Select Quiz", "Please select a quiz to start.");
            return;
        }
        try {
            // Check rules before launching timed view
            Optional<Attempt> existing = ctx.getQuizAttemptService().findStudentAttemptForQuiz(ctx.getCurrentUser(), sel.getId());
            if (existing.isPresent()) {
                showError("BR-07: You have already attempted this quiz. View your results on the Dashboard.");
                return;
            }
            if (!sel.isOpenAt(LocalDateTime.now())) {
                showError("BR-06: This quiz is not currently open.");
                return;
            }
            shell.launchTakeQuiz(sel);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refresh() {
        List<Quiz> quizzes = ctx.getQuizAttemptService().listAvailableQuizzesForStudent(ctx.getCurrentUser());
        table.setItems(FXCollections.observableArrayList(quizzes));
    }

    private void showError(String msg) {
        statusBanner.getStyleClass().setAll("banner-error");
        statusBanner.setText(msg);
        statusBanner.setVisible(true);
        statusBanner.setManaged(true);
        UiAnimations.shake(statusBanner);
    }
}
