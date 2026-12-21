package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.AppContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Eduva-styled split-screen Login view (UC-01, FR-01, NFR-05).
 */
public class LoginView extends HBox {
    private final AppContext ctx;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label usernameError = new Label();
    private final Label passwordError = new Label();
    private final Label generalError = new Label();

    public LoginView(AppContext ctx) {
        this.ctx = ctx;
        getStyleClass().add("login-root");
        setPadding(new Insets(24));
        setSpacing(28);
        setAlignment(Pos.CENTER);

        VBox leftHero = buildHeroPanel();
        VBox rightForm = buildLoginForm();

        HBox.setHgrow(leftHero, Priority.ALWAYS);
        HBox.setHgrow(rightForm, Priority.ALWAYS);
        leftHero.setMaxWidth(Double.MAX_VALUE);
        rightForm.setMaxWidth(520);

        getChildren().addAll(leftHero, rightForm);
    }

    private VBox buildHeroPanel() {
        VBox hero = new VBox(18);
        hero.getStyleClass().add("login-hero");
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPrefWidth(540);

        HBox brandRow = new HBox(10);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        Label badge = new Label("e");
        badge.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #23477D; -fx-font-size: 20px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-min-width: 38; -fx-min-height: 38; -fx-alignment: center;");
        Label brand = new Label("eduva");
        brand.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 26px; -fx-font-weight: bold;");
        brandRow.getChildren().addAll(badge, brand);

        Label headline = new Label("Powerful Tools for\nModern Education");
        headline.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label sub = new Label("Adaptive Learning, Assessment & Academic Analytics System.\nManage courses, question banks, timed quizzes, rubric marking, and personalized weak-topic practice.");
        sub.setWrapText(true);
        sub.setStyle("-fx-text-fill: #DCEEFF; -fx-font-size: 14px;");

        VBox featureBox = new VBox(10);
        featureBox.setPadding(new Insets(16, 0, 0, 0));
        featureBox.getChildren().addAll(
                heroPill("Role-based workspaces for Admin, Teacher & Student"),
                heroPill("Auto-graded MCQ & True/False + Rubric Short-Answer Marking"),
                heroPill("Adaptive Weak-Topic Practice & Class Analytics with CSV Export"),
                heroPill("Local SQLite Persistence & Salted PBKDF2 Authentication")
        );

        hero.getChildren().addAll(brandRow, headline, sub, featureBox);
        return hero;
    }

    private HBox heroPill(String text) {
        HBox pill = new HBox(10);
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.setStyle("-fx-background-color: rgba(255,255,255,0.14); -fx-background-radius: 10; -fx-padding: 10 14 10 14;");
        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: #7DD3FC; -fx-font-size: 10px;");
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px;");
        lbl.setWrapText(true);
        pill.getChildren().addAll(dot, lbl);
        return pill;
    }

    private VBox buildLoginForm() {
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(36));

        Label welcome = new Label("Welcome Back");
        welcome.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label prompt = new Label("Sign in to access your Adaptive Learning dashboard.");
        prompt.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");

        Label userLbl = new Label("Username");
        userLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        usernameField.setPromptText("Enter your username (e.g. teacher1)");
        usernameError.getStyleClass().add("field-error");
        usernameError.setVisible(false);
        usernameError.setManaged(false);

        Label passLbl = new Label("Password");
        passLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        passwordField.setPromptText("Enter your password");
        passwordField.setOnAction(e -> handleLogin());
        passwordError.getStyleClass().add("field-error");
        passwordError.setVisible(false);
        passwordError.setManaged(false);

        generalError.getStyleClass().add("banner-error");
        generalError.setWrapText(true);
        generalError.setMaxWidth(Double.MAX_VALUE);
        generalError.setVisible(false);
        generalError.setManaged(false);

        Button signInBtn = new Button("Sign In");
        signInBtn.getStyleClass().add("btn-primary");
        signInBtn.setMaxWidth(Double.MAX_VALUE);
        signInBtn.setOnAction(e -> handleLogin());

        // Quick-fill demo credentials card (NFR-07 fictional demo accounts)
        VBox demoCard = new VBox(8);
        demoCard.setStyle("-fx-background-color: #F4F7FC; -fx-border-color: #E2ECF7; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14;");
        Label demoTitle = new Label("DEMO ACCOUNTS (CLICK TO FILL)");
        demoTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #294978;");

        HBox quickButtons = new HBox(8,
                demoFillBtn("Admin", "admin", "admin123"),
                demoFillBtn("Teacher", "teacher1", "teacher123"),
                demoFillBtn("Student", "student1", "student123")
        );
        Label demoNote = new Label("admin/admin123  ·  teacher1/teacher123  ·  student1/student123");
        demoNote.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        demoCard.getChildren().addAll(demoTitle, quickButtons, demoNote);

        box.getChildren().addAll(
                welcome, prompt,
                new Region(),
                userLbl, usernameField, usernameError,
                passLbl, passwordField, passwordError,
                generalError,
                signInBtn,
                new Region(),
                demoCard
        );
        return box;
    }

    private Button demoFillBtn(String label, String user, String pass) {
        Button b = new Button(label);
        b.getStyleClass().add("btn-secondary");
        b.setOnAction(e -> {
            usernameField.setText(user);
            passwordField.setText(pass);
            clearErrors();
        });
        return b;
    }

    private void clearErrors() {
        usernameField.getStyleClass().remove("input-error");
        passwordField.getStyleClass().remove("input-error");
        usernameError.setVisible(false);
        usernameError.setManaged(false);
        passwordError.setVisible(false);
        passwordError.setManaged(false);
        generalError.setVisible(false);
        generalError.setManaged(false);
    }

    private void handleLogin() {
        clearErrors();
        try {
            User user = ctx.getAuthService().login(usernameField.getText(), passwordField.getText());
            ctx.getSessionContext().setCurrentUser(user);
            ctx.showMainShell();
        } catch (ValidationException ex) {
            if (ex.getFieldErrors().containsKey("username")) {
                usernameField.getStyleClass().add("input-error");
                usernameError.setText(ex.getFieldErrors().get("username"));
                usernameError.setVisible(true);
                usernameError.setManaged(true);
            }
            if (ex.getFieldErrors().containsKey("password")) {
                passwordField.getStyleClass().add("input-error");
                passwordError.setText(ex.getFieldErrors().get("password"));
                passwordError.setVisible(true);
                passwordError.setManaged(true);
            }
        } catch (AppException ex) {
            generalError.setText(ex.getMessage());
            generalError.setVisible(true);
            generalError.setManaged(true);
        } catch (Exception ex) {
            generalError.setText("Unexpected sign-in error: " + ex.getMessage());
            generalError.setVisible(true);
            generalError.setManaged(true);
        }
    }
}
