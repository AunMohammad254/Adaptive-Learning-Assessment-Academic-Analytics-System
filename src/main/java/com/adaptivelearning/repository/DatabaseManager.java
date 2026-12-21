package com.adaptivelearning.repository;

import com.adaptivelearning.exception.DatabaseException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Manages SQLite JDBC connections and automatic schema initialization on first run (FR-19, NFR-06).
 */
public class DatabaseManager {
    private static final String DEFAULT_DB_FILE = "adaptive-learning.db";
    private final String jdbcUrl;
    private final Path dbPath;

    public DatabaseManager() {
        this(resolveDefaultDbPath());
    }

    public static Path resolveDefaultDbPath() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        String lowerCwd = cwd.toString().toLowerCase();
        boolean isSystemDir = lowerCwd.contains("\\windows\\") || lowerCwd.startsWith("c:\\windows");
        boolean isDevWorkspace = Files.exists(cwd.resolve("pom.xml")) || Files.exists(cwd.resolve(DEFAULT_DB_FILE));
        if (!isSystemDir && isDevWorkspace && Files.isWritable(cwd)) {
            return cwd.resolve(DEFAULT_DB_FILE);
        }
        return Path.of(System.getProperty("user.home"), ".adaptivelearn", DEFAULT_DB_FILE);
    }

    public DatabaseManager(Path dbPath) {
        this.dbPath = dbPath.toAbsolutePath();
        this.jdbcUrl = "jdbc:sqlite:" + this.dbPath;
    }

    public Connection getConnection() {
        try {
            if (dbPath.getParent() != null) {
                Files.createDirectories(dbPath.getParent());
            }
            Connection conn = DriverManager.getConnection(jdbcUrl);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
                stmt.execute("PRAGMA busy_timeout = 5000;");
            }
            return conn;
        } catch (SQLException | IOException e) {
            throw new DatabaseException("Could not open database at " + dbPath + ": " + e.getMessage(), e);
        }
    }

    public void initializeSchema() {
        String schemaSql = loadSchemaSql();
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode = WAL;");
            stmt.execute("PRAGMA synchronous = NORMAL;");
            for (String statement : schemaSql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to initialize database schema: " + e.getMessage(), e);
        }
    }

    public void clearAllData() {
        String[] tables = {
                "answers", "attempts", "quiz_questions", "quizzes",
                "rubric_criteria", "mcq_options", "questions",
                "enrollments", "courses", "activity_logs", "users"
        };
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = OFF;");
                for (String t : tables) {
                    stmt.execute("DELETE FROM " + t);
                    stmt.execute("DELETE FROM sqlite_sequence WHERE name = '" + t + "'");
                }
                stmt.execute("PRAGMA foreign_keys = ON;");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to reset database: " + e.getMessage(), e);
        }
    }

    private String loadSchemaSql() {
        try (InputStream in = getClass().getResourceAsStream("/db/schema.sql")) {
            if (in == null) {
                throw new DatabaseException("Missing /db/schema.sql resource.");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new DatabaseException("Could not read /db/schema.sql: " + e.getMessage(), e);
        }
    }

    public Path getDbPath() {
        return dbPath;
    }
}
