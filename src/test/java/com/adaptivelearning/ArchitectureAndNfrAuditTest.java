package com.adaptivelearning;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automated NFR-04 architecture boundary checks verifying strict 3-layer separation.
 */
class ArchitectureAndNfrAuditTest {

    private static final Path MAIN_JAVA = Path.of("src", "main", "java", "com", "adaptivelearning");

    @Test
    void uiPackageContainsNoSqlOrJdbcImportsNfr04() throws IOException {
        Path uiDir = MAIN_JAVA.resolve("ui");
        assertTrue(Files.exists(uiDir), "UI package must exist");

        List<Path> files = listJavaFiles(uiDir);
        assertTrue(files.size() >= 10, "Expected at least 10 UI classes covering all SRS screens");

        for (Path file : files) {
            String content = Files.readString(file);
            assertFalse(content.contains("import java.sql."), "UI must not import java.sql in " + file.getFileName());
            assertFalse(content.contains("PreparedStatement"), "UI must not use JDBC PreparedStatement in " + file.getFileName());
            assertFalse(content.contains("DriverManager"), "UI must not use JDBC DriverManager in " + file.getFileName());
            assertFalse(content.contains("SELECT "), "UI must not contain SQL SELECT in " + file.getFileName());
            assertFalse(content.contains("INSERT INTO "), "UI must not contain SQL INSERT in " + file.getFileName());
            assertFalse(content.contains("DELETE FROM "), "UI must not contain SQL DELETE in " + file.getFileName());
        }
    }

    @Test
    void servicePackageContainsNoSqlOrJavaFxImportsNfr04() throws IOException {
        List<Path> files = listJavaFiles(MAIN_JAVA.resolve("service"));
        assertTrue(files.size() >= 8, "Expected service classes for all use cases");

        for (Path file : files) {
            String content = Files.readString(file);
            assertFalse(content.contains("import java.sql."), "Service must not import java.sql in " + file.getFileName());
            assertFalse(content.contains("import javafx."), "Service must not import javafx in " + file.getFileName());
        }
    }

    @Test
    void modelPackageIsIndependentOfSqlAndJavaFxNfr04() throws IOException {
        List<Path> files = listJavaFiles(MAIN_JAVA.resolve("model"));
        assertTrue(files.size() >= 15, "Expected rich OOP domain model");

        for (Path file : files) {
            String content = Files.readString(file);
            assertFalse(content.contains("import java.sql."), "Model must not import java.sql in " + file.getFileName());
            assertFalse(content.contains("import javafx."), "Model must not import javafx in " + file.getFileName());
        }
    }

    private List<Path> listJavaFiles(Path dir) throws IOException {
        try (Stream<Path> stream = Files.walk(dir)) {
            return stream
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.getFileName().toString().equals("package-info.java"))
                    .toList();
        }
    }
}
