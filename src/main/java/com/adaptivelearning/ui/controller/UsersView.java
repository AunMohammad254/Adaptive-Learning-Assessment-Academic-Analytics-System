package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import com.adaptivelearning.ui.StatusBadgeCell;
import com.adaptivelearning.ui.UiAnimations;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Admin User Account Management screen (UC-02, FR-02, FR-18).
 */
public class UsersView extends HBox {
    private final AppContext ctx;
    private final TableView<User> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final TextField usernameField = new TextField();
    private final TextField fullNameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final ComboBox<Role> roleCombo = new ComboBox<>();
    private final Label statusBanner = new Label();
    private final Label formError = new Label();
    private User editingUser = null;

    public UsersView(AppContext ctx) {
        this.ctx = ctx;
        setSpacing(18);

        VBox leftCard = buildTableCard();
        VBox rightCard = buildFormCard();
        HBox.setHgrow(leftCard, Priority.ALWAYS);
        rightCard.setPrefWidth(360);

        getChildren().addAll(leftCard, rightCard);
        refreshTable();
    }

    private VBox buildTableCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        searchField.setPromptText("Search by username or full name...");
        searchField.textProperty().addListener((obs, o, n) -> refreshTable());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button newBtn = new Button("+ New User");
        newBtn.getStyleClass().add("btn-primary");
        newBtn.setOnAction(e -> clearForm());

        Button toggleBtn = new Button("Deactivate / Activate");
        toggleBtn.getStyleClass().add("btn-danger");
        toggleBtn.setOnAction(e -> toggleActive());

        toolbar.getChildren().addAll(searchField, newBtn, toggleBtn);

        table.setPlaceholder(new Label("No user accounts match your filter."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<User, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));
        roleCol.setCellFactory(StatusBadgeCell.forStatus());
        TableColumn<User, String> activeCol = new TableColumn<>("Status");
        activeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Active" : "Deactivated"));
        activeCol.setCellFactory(StatusBadgeCell.forStatus());
        table.getColumns().setAll(List.of(userCol, nameCol, roleCol, activeCol));

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                populateForm(sel);
            }
        });

        statusBanner.setMaxWidth(Double.MAX_VALUE);
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        card.getChildren().addAll(toolbar, statusBanner, table);
        return card;
    }

    private VBox buildFormCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("Create / Edit User");
        title.getStyleClass().add("section-title");

        roleCombo.setItems(FXCollections.observableArrayList(Role.values()));
        roleCombo.setValue(Role.STUDENT);
        roleCombo.setMaxWidth(Double.MAX_VALUE);

        usernameField.setPromptText("e.g. student4");
        fullNameField.setPromptText("e.g. Nadia Karim");
        passwordField.setPromptText("Required for new user; optional on edit");

        formError.getStyleClass().add("field-error");
        formError.setWrapText(true);
        formError.setVisible(false);
        formError.setManaged(false);

        Button saveBtn = new Button("Save User");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> saveUser());

        Button clearBtn = new Button("Reset Form");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setOnAction(e -> clearForm());

        card.getChildren().addAll(
                title,
                new Label("Username"), usernameField,
                new Label("Full Name"), fullNameField,
                new Label("Role"), roleCombo,
                new Label("Password"), passwordField,
                formError,
                saveBtn, clearBtn
        );
        return card;
    }

    private void populateForm(User user) {
        editingUser = user;
        usernameField.setText(user.getUsername());
        usernameField.setDisable(true);
        fullNameField.setText(user.getFullName());
        roleCombo.setValue(user.getRole());
        passwordField.clear();
        hideFormError();
    }

    private void clearForm() {
        editingUser = null;
        table.getSelectionModel().clearSelection();
        usernameField.clear();
        usernameField.setDisable(false);
        fullNameField.clear();
        passwordField.clear();
        roleCombo.setValue(Role.STUDENT);
        hideFormError();
    }

    private void saveUser() {
        hideFormError();
        try {
            if (editingUser == null) {
                ctx.getUserService().createUser(ctx.getCurrentUser(),
                        usernameField.getText(), passwordField.getText(), fullNameField.getText(), roleCombo.getValue());
                showBanner("User created successfully.", true);
            } else {
                ctx.getUserService().updateUser(ctx.getCurrentUser(),
                        editingUser.getId(), fullNameField.getText(), roleCombo.getValue(), passwordField.getText());
                showBanner("User updated successfully.", true);
            }
            clearForm();
            refreshTable();
        } catch (ValidationException ex) {
            if (ex.getFieldErrors().containsKey("username")) usernameField.getStyleClass().add("input-error");
            if (ex.getFieldErrors().containsKey("fullName")) fullNameField.getStyleClass().add("input-error");
            if (ex.getFieldErrors().containsKey("password")) passwordField.getStyleClass().add("input-error");
            if (ex.getFieldErrors().containsKey("role")) roleCombo.getStyleClass().add("input-error");
            showFormError(String.join("\n", ex.getFieldErrors().values()));
        } catch (AppException ex) {
            showFormError(ex.getMessage());
        }
    }

    private void toggleActive() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogUtil.showInfo("Select User", "Please select a user from the table first.");
            return;
        }
        boolean targetActive = !selected.isActive();
        String verb = targetActive ? "activate" : "deactivate";
        if (!DialogUtil.confirm("Confirm " + verb, "Are you sure you want to " + verb + " " + selected.getUsername() + "?",
                targetActive ? "This user will be able to sign in again." : "Deactivated users cannot log in (FR-02).")) {
            return;
        }
        try {
            ctx.getUserService().setUserActive(ctx.getCurrentUser(), selected.getId(), targetActive);
            showBanner("User '" + selected.getUsername() + "' is now " + (targetActive ? "Active." : "Deactivated."), true);
            refreshTable();
        } catch (AppException ex) {
            showBanner(ex.getMessage(), false);
        }
    }

    private void refreshTable() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        List<User> filtered = ctx.getUserService().listAllUsers(ctx.getCurrentUser()).stream()
                .filter(u -> q.isEmpty() || u.getUsername().toLowerCase().contains(q) || u.getFullName().toLowerCase().contains(q))
                .toList();
        table.setItems(FXCollections.observableArrayList(filtered));
    }

    private void showFormError(String msg) {
        formError.setText(msg);
        formError.setVisible(true);
        formError.setManaged(true);
        UiAnimations.shake(formError);
    }

    private void hideFormError() {
        usernameField.getStyleClass().remove("input-error");
        fullNameField.getStyleClass().remove("input-error");
        passwordField.getStyleClass().remove("input-error");
        roleCombo.getStyleClass().remove("input-error");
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
