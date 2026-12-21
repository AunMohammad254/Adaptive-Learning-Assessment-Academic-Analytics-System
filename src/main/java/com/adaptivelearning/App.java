package com.adaptivelearning;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Starts the JavaFX app. For now it only opens a placeholder window, to prove the setup works.
 * The Login screen replaces this window when it is ready.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Adaptive Learning System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label note = new Label("Project setup works. Screens will be added here.");

        VBox root = new VBox(12, title, note);
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Adaptive Learning System");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();
    }
}
