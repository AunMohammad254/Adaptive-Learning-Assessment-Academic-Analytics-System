package com.adaptivelearning.ui;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.util.Duration;

import java.util.List;

/**
 * Smooth JavaFX micro-interactions and transitions for an Eduva-grade fluid UX.
 */
public final class UiAnimations {
    private UiAnimations() {}

    /**
     * Smoothly fades and glides a node upward into place.
     */
    public static void fadeSlideIn(Node node, double fromY, int durationMs) {
        if (node == null) return;
        node.setOpacity(0);
        node.setTranslateY(fromY);

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setFromY(fromY);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(fade, slide).play();
    }

    /**
     * Smoothly glides a node horizontally (ideal for quiz question switching).
     */
    public static void slideHorizontal(Node node, double fromX, int durationMs) {
        if (node == null) return;
        node.setOpacity(0);
        node.setTranslateX(fromX);

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setFromX(fromX);
        slide.setToX(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(fade, slide).play();
    }

    /**
     * Cascades a list of cards in with staggered fade + upward glide.
     */
    public static void staggerIn(List<? extends Node> nodes, int delayStepMs) {
        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            node.setOpacity(0);
            node.setTranslateY(14);

            PauseTransition delay = new PauseTransition(Duration.millis((long) i * delayStepMs));
            FadeTransition fade = new FadeTransition(Duration.millis(260), node);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(260), node);
            slide.setFromY(14);
            slide.setToY(0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            new SequentialTransition(delay, new ParallelTransition(fade, slide)).play();
        }
    }

    /**
     * Subtle hover elevation lift for cards and interactive tiles.
     */
    public static void addHoverLift(Node node) {
        if (node == null) return;
        node.setOnMouseEntered(e -> {
            TranslateTransition up = new TranslateTransition(Duration.millis(150), node);
            up.setToY(-3);
            up.setInterpolator(Interpolator.EASE_OUT);
            ScaleTransition grow = new ScaleTransition(Duration.millis(150), node);
            grow.setToX(1.012);
            grow.setToY(1.012);
            grow.setInterpolator(Interpolator.EASE_OUT);
            new ParallelTransition(up, grow).play();
        });
        node.setOnMouseExited(e -> {
            TranslateTransition down = new TranslateTransition(Duration.millis(150), node);
            down.setToY(0);
            down.setInterpolator(Interpolator.EASE_OUT);
            ScaleTransition shrink = new ScaleTransition(Duration.millis(150), node);
            shrink.setToX(1.0);
            shrink.setToY(1.0);
            shrink.setInterpolator(Interpolator.EASE_OUT);
            new ParallelTransition(down, shrink).play();
        });
    }

    /**
     * Tactile press micro-scale for buttons.
     */
    public static void addPressScale(ButtonBase button) {
        if (button == null) return;
        button.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(90), button);
            st.setToX(0.97);
            st.setToY(0.97);
            st.play();
        });
        button.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(120), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    /**
     * Smoothly animates a numeric KPI label from 0 up to targetValue.
     */
    public static void animateNumber(Label label, double targetValue, String formatPattern, int durationMs) {
        if (label == null) return;
        Timeline timeline = new Timeline();
        int frames = 24;
        for (int i = 0; i <= frames; i++) {
            double progress = (double) i / frames;
            double eased = 1.0 - Math.pow(1.0 - progress, 3);
            double current = targetValue * eased;
            String text = formatPattern.contains("%d")
                    ? String.format(formatPattern, Math.round(current))
                    : String.format(formatPattern, current);
            timeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(durationMs * progress),
                    e -> label.setText(text)
            ));
        }
        timeline.play();
    }

    /**
     * Smoothly fills a ProgressBar from 0 to target (0.0..1.0).
     */
    public static void animateProgress(ProgressBar bar, double target, int durationMs) {
        if (bar == null) return;
        double clamped = Math.max(0.0, Math.min(1.0, target));
        bar.setProgress(0.0);
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.progressProperty(), 0.0)),
                new KeyFrame(Duration.millis(durationMs), new KeyValue(bar.progressProperty(), clamped, Interpolator.EASE_OUT))
        );
        tl.play();
    }

    /**
     * Horizontal shake feedback for invalid login / validation errors.
     */
    public static void shake(Node node) {
        if (node == null) return;
        TranslateTransition tt = new TranslateTransition(Duration.millis(55), node);
        tt.setFromX(0);
        tt.setByX(8);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }

    /**
     * Single gentle pulse for urgent indicators (e.g. timer < 60s).
     */
    public static void pulseOnce(Node node) {
        if (node == null) return;
        ScaleTransition st = new ScaleTransition(Duration.millis(220), node);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(1.05);
        st.setToY(1.05);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }
}
