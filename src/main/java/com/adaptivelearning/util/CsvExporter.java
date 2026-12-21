package com.adaptivelearning.util;

import com.adaptivelearning.exception.AppException;
import com.adaptivelearning.model.Exportable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * RFC 4180 CSV exporter for any Exportable model (FR-17).
 */
public final class CsvExporter {
    private CsvExporter() {}

    public static String toCsvString(Exportable exportable) {
        if (exportable == null) {
            throw new IllegalArgumentException("Exportable object must not be null.");
        }
        StringBuilder sb = new StringBuilder();
        appendRow(sb, exportable.getCsvHeaders());
        List<String[]> rows = exportable.toCsvRows();
        if (rows != null) {
            for (String[] row : rows) {
                appendRow(sb, row);
            }
        }
        return sb.toString();
    }

    public static void exportToFile(Exportable exportable, Path targetFile) {
        try {
            if (targetFile.getParent() != null) {
                Files.createDirectories(targetFile.getParent());
            }
            Files.writeString(targetFile, toCsvString(exportable), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AppException("Could not write CSV file to " + targetFile + ": " + e.getMessage(), e);
        }
    }

    private static void appendRow(StringBuilder sb, String[] columns) {
        if (columns == null) return;
        for (int i = 0; i < columns.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(columns[i]));
        }
        sb.append(System.lineSeparator());
    }

    static String escape(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) return value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
