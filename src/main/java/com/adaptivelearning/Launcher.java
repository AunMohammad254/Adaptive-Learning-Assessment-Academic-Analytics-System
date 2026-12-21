package com.adaptivelearning;

import javafx.application.Application;

/**
 * Run this class from an IDE. Java refuses to start a class that extends Application
 * when JavaFX is on the normal classpath, so this small class starts {@link App} for us.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
