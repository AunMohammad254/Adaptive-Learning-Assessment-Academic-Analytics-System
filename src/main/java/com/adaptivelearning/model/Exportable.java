package com.adaptivelearning.model;

import java.util.List;

/**
 * Contract for reports or entities that can be exported to CSV (FR-17).
 */
public interface Exportable {
    String[] getCsvHeaders();
    List<String[]> toCsvRows();
}
