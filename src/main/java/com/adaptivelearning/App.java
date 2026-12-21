package com.adaptivelearning;

import com.adaptivelearning.ui.AppContext;
import com.adaptivelearning.ui.DialogUtil;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * JavaFX entry point for the Adaptive Learning, Assessment & Academic Analytics System.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        // NFR-02: Never crash silently on uncaught UI exceptions; show a clear message instead.
        Thread.setDefaultUncaughtExceptionHandler((t, e) ->
                Platform.runLater(() -> DialogUtil.showError("Application Error", e.getMessage())));

        try {
            AppContext context = new AppContext(stage, null);
            stage.setMinWidth(1040);
            stage.setMinHeight(680);
            context.showLogin();
            stage.show();
        } catch (Exception ex) {
            DialogUtil.showError("Startup Error", "Could not start the application: " + ex.getMessage());
        }
    }
}
