package com.adaptivelearning.ui.controller;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.exception.ValidationException;
import com.adaptivelearning.model.User;
import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.AppLogo;
import com.adaptivelearning.ui.IconFactory;
import com.adaptivelearning.ui.UiAnimations;
import org.kordamp.ikonli.feather.Feather;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Eduva-styled split-screen Login view with floating dashboard preview card and smooth micro-animations (UC-01, FR-01, NFR-05).
 */
public class LoginView extends HBox {
    private final AppContext ctx;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label usernameError = new Label();
    private final Label passwordError = new Label();
    private final Label generalError = new Label();
    private VBox rightFormCard;

    public LoginView(AppContext ctx) {
        this.ctx = ctx;
        getStyleClass().add("login-root");
        setPadding(new Insets(26));
        setSpacing(26);
        setAlignment(Pos.CENTER);

        VBox leftHero = buildHeroPanel();
        rightFormCard = buildLoginForm();

        HBox.setHgrow(leftHero, Priority.ALWAYS);
        HBox.setHgrow(rightFormCard, Priority.ALWAYS);
        leftHero.setMaxWidth(Double.MAX_VALUE);
        rightFormCard.setMaxWidth(500);

        getChildren().addAll(leftHero, rightFormCard);

        UiAnimations.staggerIn(List.of(leftHero, rightFormCard), 90);
    }

    private VBox buildHeroPanel() {
        VBox hero = new VBox(16);
        hero.getStyleClass().add("login-hero");
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPrefWidth(560);

        HBox brandRow = new HBox(12);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        AppLogo logoMark = new AppLogo(44);
        Label brand = new Label("AdaptiveLearn");
        brand.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 24px; -fx-font-weight: bold;");
        brandRow.getChildren().addAll(logoMark, brand);

        Label headline = new Label("Powerful Tools for\nModern Education");
        headline.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label sub = new Label("Simplify course management, timed assessments, rubric marking, and adaptive weak-topic analytics in one desktop workspace.");
        sub.setWrapText(true);
        sub.setStyle("-fx-text-fill: #DCEEFF; -fx-font-size: 13.5px;");

        // Floating Mini-Dashboard Preview Card (inspired by Eduva Figma Login Screenshot)
        VBox previewCard = new VBox(12);
        previewCard.setStyle("-fx-background-color: rgba(255,255,255,0.96); -fx-background-radius: 14; -fx-padding: 16; -fx-effect: dropshadow(gaussian, rgba(7,16,38,0.22), 20, 0, 0, 8);");

        HBox miniHeader = new HBox(8);
        miniHeader.setAlignment(Pos.CENTER_LEFT);
        Label liveDot = new Label("●");
        liveDot.setStyle("-fx-text-fill: #16A34A; -fx-font-size: 11px;");
        Label previewTitle = new Label("Academic Analytics Preview");
        previewTitle.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-font-size: 13px;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label pill = new Label("SQLite · JavaFX 21");
        pill.getStyleClass().add("badge-info");
        miniHeader.getChildren().addAll(liveDot, previewTitle, sp, pill);

        HBox miniKpis = new HBox(10,
                miniStat("Auto-Grading", "MCQ & T/F", "#EBF4FF", "#23477D"),
                miniStat("Rubric Marking", "Short Answer", "#ECFDF5", "#15803D"),
                miniStat("Adaptive", "Weak Topics", "#FFFBEB", "#B45309")
        );
        miniKpis.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        // Mini bar chart visual
        HBox bars = new HBox(10);
        bars.setAlignment(Pos.BOTTOM_CENTER);
        bars.setPrefHeight(54);
        bars.setPadding(new Insets(6, 4, 0, 4));
        double[] heights = {24, 38, 30, 48, 42, 52, 36};
        for (int i = 0; i < heights.length; i++) {
            Region bar = new Region();
            bar.setPrefWidth(26);
            bar.setPrefHeight(heights[i]);
            bar.setMaxHeight(heights[i]);
            String color = (i % 2 == 0) ? "#23477D" : "#0E8EE9";
            bar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 5 5 2 2;");
            HBox.setHgrow(bar, Priority.ALWAYS);
            bars.getChildren().add(bar);
        }

        previewCard.getChildren().addAll(miniHeader, miniKpis, bars);
        UiAnimations.addHoverLift(previewCard);

        hero.getChildren().addAll(brandRow, headline, sub, previewCard);
        return hero;
    }

    private VBox miniStat(String title, String val, String bg, String fg) {
        VBox box = new VBox(2);
        box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 10; -fx-padding: 10;");
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748B; -fx-font-weight: bold;");
        Label v = new Label(val);
        v.setStyle("-fx-font-size: 13px; -fx-text-fill: " + fg + "; -fx-font-weight: bold;");
        box.getChildren().addAll(t, v);
        return box;
    }

    private VBox buildLoginForm() {
        VBox box = new VBox(13);
        box.getStyleClass().add("login-card");
        box.setAlignment(Pos.CENTER_LEFT);

        HBox welcomeRow = new HBox(10);
        welcomeRow.setAlignment(Pos.CENTER_LEFT);
        Label welcome = new Label("Welcome Back");
        welcome.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button modeToggle = new Button(ctx.isDarkMode() ? "Light" : "Dark");
        modeToggle.setGraphic(IconFactory.of(ctx.isDarkMode() ? Feather.SUN : Feather.MOON, 14));
        modeToggle.setGraphicTextGap(6);
        modeToggle.getStyleClass().add("btn-secondary");
        modeToggle.setStyle("-fx-background-radius: 16; -fx-border-radius: 16; -fx-padding: 5 12 5 12;");
        UiAnimations.addPressScale(modeToggle);
        modeToggle.setOnAction(e -> {
            ctx.toggleDarkMode();
            modeToggle.setText(ctx.isDarkMode() ? "Light" : "Dark");
            modeToggle.setGraphic(IconFactory.of(ctx.isDarkMode() ? Feather.SUN : Feather.MOON, 14));
        });
        welcomeRow.getChildren().addAll(welcome, sp, modeToggle);

        Label prompt = new Label("Sign in to access your Adaptive Learning dashboard.");
        prompt.setStyle("-fx-opacity: 0.72; -fx-font-size: 13px;");

        Label userLbl = new Label("Username");
        userLbl.setStyle("-fx-font-weight: bold;");
        usernameField.setPromptText("Enter your username (e.g. teacher1)");
        usernameError.getStyleClass().add("field-error");
        usernameError.setVisible(false);
        usernameError.setManaged(false);

        Label passLbl = new Label("Password");
        passLbl.setStyle("-fx-font-weight: bold;");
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
        signInBtn.setStyle("-fx-padding: 12 18 12 18; -fx-font-size: 14px;");
        UiAnimations.addPressScale(signInBtn);
        signInBtn.setOnAction(e -> handleLogin());

        // Quick-fill demo credentials card (NFR-07 fictional demo accounts)
        VBox demoCard = new VBox(8);
        demoCard.getStyleClass().add("sidebar-info-card");
        Label demoTitle = new Label("QUICK DEMO SIGN-IN (CLICK ROLE TO FILL)");
        demoTitle.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold;");

        HBox quickButtons = new HBox(8,
                demoFillBtn("Admin", "admin", "admin123"),
                demoFillBtn("Teacher", "teacher1", "teacher123"),
                demoFillBtn("Student", "student1", "student123")
        );
        quickButtons.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        Label demoNote = new Label("admin/admin123  ·  teacher1/teacher123  ·  student1/student123");
        demoNote.setStyle("-fx-font-size: 11px; -fx-opacity: 0.72;");
        demoCard.getChildren().addAll(demoTitle, quickButtons, demoNote);

        box.getChildren().addAll(
                welcomeRow, prompt,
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
        b.setMaxWidth(Double.MAX_VALUE);
        UiAnimations.addPressScale(b);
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
            UiAnimations.shake(rightFormCard);
        } catch (AppException ex) {
            generalError.setText(ex.getMessage());
            generalError.setVisible(true);
            generalError.setManaged(true);
            UiAnimations.shake(rightFormCard);
        } catch (Exception ex) {
            generalError.setText("Unexpected sign-in error: " + ex.getMessage());
            generalError.setVisible(true);
            generalError.setManaged(true);
            UiAnimations.shake(rightFormCard);
        }
    }
}
