package com.adaptivelearning.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * Animated circular radial mastery gauge inspired by Eduva Bento & Dark Glass styles (2 + 4).
 */
public class RadialGauge extends StackPane {

    public RadialGauge(double percentage, String subtitle, boolean darkMode) {
        double clamped = Math.max(0.0, Math.min(100.0, percentage));
        double size = 166;
        double radius = 66;

        setPrefSize(size, size);
        setMinSize(size, size);
        setMaxSize(size, size);

        Pane arcLayer = new Pane();
        arcLayer.setPrefSize(size, size);

        Arc track = new Arc(size / 2, size / 2, radius, radius, 90, -360);
        track.setType(ArcType.OPEN);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(darkMode ? Color.web("#1E293B") : Color.web("#E6EEF8"));
        track.setStrokeWidth(14);

        Arc valueArc = new Arc(size / 2, size / 2, radius, radius, 90, 0);
        valueArc.setType(ArcType.OPEN);
        valueArc.setFill(Color.TRANSPARENT);
        Color accent = resolveAccentColor(clamped, darkMode);
        valueArc.setStroke(accent);
        valueArc.setStrokeWidth(14);
        valueArc.setStrokeLineCap(StrokeLineCap.ROUND);

        arcLayer.getChildren().addAll(track, valueArc);

        Label pctLabel = new Label("0%");
        pctLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: "
                + (darkMode ? "#F8FAFC" : "#0F172A") + ";");

        Label badge = new Label(subtitle);
        badge.getStyleClass().add(clamped >= 70 ? "badge-success" : (clamped >= 50 ? "badge-info" : "badge-danger"));

        VBox center = new VBox(4, pctLabel, badge);
        center.setAlignment(Pos.CENTER);

        getChildren().addAll(arcLayer, center);

        // Smooth ease-out arc sweep + counter animation
        double targetAngle = -(clamped / 100.0) * 360.0;
        Timeline arcAnim = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(valueArc.lengthProperty(), 0)),
                new KeyFrame(Duration.millis(680), new KeyValue(valueArc.lengthProperty(), targetAngle, Interpolator.EASE_OUT))
        );
        arcAnim.play();
        UiAnimations.animateNumber(pctLabel, clamped, "%.1f%%", 620);
    }

    private Color resolveAccentColor(double pct, boolean darkMode) {
        if (pct >= 75) return darkMode ? Color.web("#34D399") : Color.web("#0E8EE9");
        if (pct >= 50) return darkMode ? Color.web("#38BDF8") : Color.web("#23477D");
        return darkMode ? Color.web("#FB7185") : Color.web("#EF4444");
    }
}
