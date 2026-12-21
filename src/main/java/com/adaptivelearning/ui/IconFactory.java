package com.adaptivelearning.ui;

import javafx.scene.paint.Paint;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Factory for crisp Ikonli Feather vector icons used across all JavaFX views.
 */
public final class IconFactory {
    private IconFactory() {}

    public static FontIcon of(Feather icon, int size) {
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(size);
        return fi;
    }

    public static FontIcon of(Feather icon, int size, String hexColor) {
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(size);
        fi.setIconColor(Paint.valueOf(hexColor));
        return fi;
    }
}
