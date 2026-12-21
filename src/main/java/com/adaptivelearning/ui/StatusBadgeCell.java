package com.adaptivelearning.ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Renders crisp Eduva-styled pill badges inside JavaFX TableView cells.
 */
public final class StatusBadgeCell {
    private StatusBadgeCell() {}

    public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> forStatus() {
        return col -> new TableCell<>() {
            private final Label pill = new Label();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isBlank()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                pill.setText(item);
                pill.getStyleClass().setAll(resolveBadgeClass(item));
                setGraphic(pill);
                setText(null);
            }
        };
    }

    private static String resolveBadgeClass(String text) {
        String lower = text.toLowerCase();
        if (lower.contains("active") && !lower.contains("deact") && !lower.contains("inact")) return "badge-success";
        if (lower.contains("pass") || lower.contains("graded") || lower.contains("published")
                || lower.contains("completed") || lower.contains("open now") || lower.equals("easy")) {
            return "badge-success";
        }
        if (lower.contains("pending") || lower.contains("draft") || lower.contains("upcoming")
                || lower.contains("waiting") || lower.equals("medium")) {
            return "badge-warning";
        }
        if (lower.contains("fail") || lower.contains("deactivated") || lower.contains("archived")
                || lower.contains("closed") || lower.equals("hard")) {
            return "badge-danger";
        }
        if (lower.contains("admin") || lower.contains("teacher") || lower.contains("mcq")) {
            return "badge-info";
        }
        return "badge-neutral";
    }
}
