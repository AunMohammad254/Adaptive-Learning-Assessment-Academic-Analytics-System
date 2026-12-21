package com.adaptivelearning.ui;

import com.adaptivelearning.model.Attempt;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 28-day Learning Activity Heatmap inspired by the Eduva Bento dashboard (Style 2).
 */
public class ActivityHeatmap extends VBox {

    public ActivityHeatmap(List<Attempt> attempts, boolean darkMode) {
        setSpacing(10);

        Map<LocalDate, Integer> counts = new HashMap<>();
        if (attempts != null) {
            for (Attempt a : attempts) {
                if (a.getStartedAt() != null) {
                    LocalDate day = a.getStartedAt().toLocalDate();
                    counts.merge(day, 1, Integer::sum);
                }
            }
        }

        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);

        // Day headers (Mon..Sun)
        DayOfWeek[] days = DayOfWeek.values();
        for (int col = 0; col < 7; col++) {
            Label d = new Label(days[col].getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            d.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + (darkMode ? "#64748B" : "#94A3B8") + ";");
            grid.add(d, col, 0);
        }

        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(27);
        for (int i = 0; i < 28; i++) {
            LocalDate date = start.plusDays(i);
            int c = counts.getOrDefault(date, 0);
            int row = (i / 7) + 1;
            int col = i % 7;

            Region cell = new Region();
            cell.setPrefSize(32, 24);
            cell.setStyle("-fx-background-color: " + colorForCount(c, darkMode) + "; -fx-background-radius: 6;");
            Tooltip.install(cell, new Tooltip(date + ": " + c + (c == 1 ? " quiz attempt" : " quiz attempts")));
            UiAnimations.addHoverLift(cell);
            grid.add(cell, col, row);
        }

        HBox legend = new HBox(6);
        legend.setAlignment(Pos.CENTER_LEFT);
        Label less = new Label("Less");
        less.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748B;");
        Label more = new Label("More");
        more.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748B;");
        legend.getChildren().add(less);
        for (int lvl = 0; lvl <= 3; lvl++) {
            Region sw = new Region();
            sw.setPrefSize(14, 14);
            sw.setStyle("-fx-background-color: " + colorForCount(lvl, darkMode) + "; -fx-background-radius: 4;");
            legend.getChildren().add(sw);
        }
        legend.getChildren().add(more);

        getChildren().addAll(grid, legend);
    }

    private String colorForCount(int count, boolean darkMode) {
        if (darkMode) {
            if (count <= 0) return "#1E293B";
            if (count == 1) return "#0369A1";
            if (count == 2) return "#0EA5E9";
            return "#38BDF8";
        } else {
            if (count <= 0) return "#EBF4FF";
            if (count == 1) return "#73B1E4";
            if (count == 2) return "#0E8EE9";
            return "#23477D";
        }
    }
}
