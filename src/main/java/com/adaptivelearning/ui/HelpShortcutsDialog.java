package com.adaptivelearning.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Quick Help & Keyboard Shortcuts overlay (F1 / ? button) supporting NFR-01 usability.
 */
public final class HelpShortcutsDialog {
    private HelpShortcutsDialog() {}

    public static void show(AppContext ctx) {
        Stage dialog = new Stage();
        dialog.initOwner(ctx.getPrimaryStage());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Quick Guide & Keyboard Shortcuts");

        VBox root = new VBox(14);
        root.setPadding(new Insets(22));
        root.setPrefWidth(520);

        Label title = new Label("Quick Guide & Shortcuts");
        title.getStyleClass().add("page-title");

        VBox shortcutsCard = new VBox(8);
        shortcutsCard.getStyleClass().add("card");
        Label scTitle = new Label("Keyboard Shortcuts");
        scTitle.getStyleClass().add("section-title");
        shortcutsCard.getChildren().addAll(
                scTitle,
                shortcutRow("Ctrl + D", "Toggle Light / Dark Mode anywhere"),
                shortcutRow("F1", "Open this Quick Guide & Shortcuts dialog"),
                shortcutRow("← / →", "Navigate Previous / Next question during a quiz"),
                shortcutRow("Enter", "Submit login form from Password field")
        );

        VBox guideCard = new VBox(8);
        guideCard.getStyleClass().add("card");
        Label gTitle = new Label("Quick Role Workflows");
        gTitle.getStyleClass().add("section-title");
        guideCard.getChildren().addAll(
                gTitle,
                new Label("• Student: Open Quizzes → Start an Open Quiz → View Results & Interactive Weak-Topic Practice on Dashboard."),
                new Label("• Teacher: Manage Question Bank (or Import CSV) → Build, Preview & Publish Quiz → Grade Short Answers → Export CSV."),
                new Label("• Admin: Manage Users & Enrollments → Inspect Activity Log → Use 'Reset Demo Data' anytime for clean demos.")
        );
        guideCard.getChildren().forEach(n -> {
            if (n instanceof Label l) l.setWrapText(true);
        });

        Button closeBtn = new Button("Got It");
        closeBtn.getStyleClass().add("btn-primary");
        UiAnimations.addPressScale(closeBtn);
        closeBtn.setOnAction(e -> dialog.close());
        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(title, shortcutsCard, guideCard, footer);

        Scene scene = new Scene(root);
        String cssPath = ctx.isDarkMode() ? "/css/eduva-dark.css" : "/css/eduva-theme.css";
        scene.getStylesheets().add(HelpShortcutsDialog.class.getResource(cssPath).toExternalForm());
        dialog.setScene(scene);
        UiAnimations.fadeSlideIn(root, 10, 180);
        dialog.showAndWait();
    }

    private static HBox shortcutRow(String key, String desc) {
        Label k = new Label(key);
        k.getStyleClass().add("badge-info");
        k.setMinWidth(74);
        k.setAlignment(Pos.CENTER);
        Label d = new Label(desc);
        d.setWrapText(true);
        HBox row = new HBox(12, k, d);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
