package com.adaptivelearning.ui;

import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Custom vector brand mark for Logo 1 ("Adaptive Pulse": graduation cap + rising analytics bars).
 * Scales crisply to any size for the Login hero, Sidebar, and Windows taskbar/titlebar icon.
 */
public class AppLogo extends StackPane {

    public AppLogo(double size) {
        setPrefSize(size, size);
        setMinSize(size, size);
        setMaxSize(size, size);

        double s = size / 160.0; // normalized to 160x160 design coordinates
        Pane canvas = new Pane();
        canvas.setPrefSize(size, size);

        Rectangle bg = new Rectangle(size, size);
        bg.setArcWidth(38 * s * 2);
        bg.setArcHeight(38 * s * 2);
        bg.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.55, Color.web("#0E8EE9")),
                new Stop(1.0, Color.web("#38BDF8"))));

        // 3 rising analytics bars
        Rectangle bar1 = new Rectangle(38 * s, 96 * s, 18 * s, 32 * s);
        bar1.setArcWidth(10 * s);
        bar1.setArcHeight(10 * s);
        bar1.setFill(Color.rgb(255, 255, 255, 0.68));

        Rectangle bar2 = new Rectangle(71 * s, 76 * s, 18 * s, 52 * s);
        bar2.setArcWidth(10 * s);
        bar2.setArcHeight(10 * s);
        bar2.setFill(Color.rgb(255, 255, 255, 0.86));

        Rectangle bar3 = new Rectangle(104 * s, 54 * s, 18 * s, 74 * s);
        bar3.setArcWidth(10 * s);
        bar3.setArcHeight(10 * s);
        bar3.setFill(Color.WHITE);

        // Graduation cap diamond chevron
        Polygon cap = new Polygon(
                80 * s, 26 * s,
                130 * s, 48 * s,
                80 * s, 68 * s,
                30 * s, 48 * s
        );
        cap.setFill(Color.rgb(255, 255, 255, 0.96));

        // Glowing pulse tassel node
        Circle pulseNode = new Circle(128 * s, 48 * s, 5.5 * s, Color.web("#7DD3FC"));

        canvas.getChildren().addAll(bg, bar1, bar2, bar3, cap, pulseNode);
        getChildren().add(canvas);
    }

    /**
     * Renders the Adaptive Pulse vector mark into a transparent JavaFX Image for Stage.getIcons().
     */
    public static Image createWindowIcon(int size) {
        AppLogo logo = new AppLogo(size);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage image = new WritableImage(size, size);
        return logo.snapshot(params, image);
    }
}
