import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Module4Manager {

    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS module4_records ("
                   + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                   + "title TEXT NOT NULL, "
                   + "status TEXT, "
                   + "created_date TEXT"
                   + ")";

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {
            if (conn != null) {
                stmt.execute(sql);
                System.out.println("Table 'module4_records' is ready.");
            }
        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    public static void insertRecord(String title, String status, String createdDate) {
        String sql = "INSERT INTO module4_records(title, status, created_date) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setString(1, title);
                pstmt.setString(2, status);
                pstmt.setString(3, createdDate);
                pstmt.executeUpdate();
                System.out.println("Inserted record: " + title);
            }
        } catch (SQLException e) {
            System.out.println("Error inserting record: " + e.getMessage());
        }
    }

    public static void viewRecords() {
        String sql = "SELECT id, title, status, created_date FROM module4_records";

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (conn != null) {
                System.out.println("--- Module 4 Records ---");
                while (rs.next()) {
                    System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("title") + " | " +
                        rs.getString("status") + " | " +
                        rs.getString("created_date")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading records: " + e.getMessage());
        }
    }
    public static void updateStatus(int id, String newStatus) {
        String sql = "UPDATE module4_records SET status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, id);
                int rows = pstmt.executeUpdate();
                System.out.println("Updated rows: " + rows);
            }
        } catch (SQLException e) {
            System.out.println("Error updating record: " + e.getMessage());
        }
    }

    public static void deleteRecord(int id) {
        String sql = "DELETE FROM module4_records WHERE id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setInt(1, id);
                int rows = pstmt.executeUpdate();
                System.out.println("Deleted rows: " + rows);
            }
        } catch (SQLException e) {
            System.out.println("Error deleting record: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
    	createTable();
        insertRecord("Sample Entry 1", "Active", "2026-12-17");
        updateStatus(1, "Completed");
        viewRecords();
        deleteRecord(1);
        viewRecords();
    }
}