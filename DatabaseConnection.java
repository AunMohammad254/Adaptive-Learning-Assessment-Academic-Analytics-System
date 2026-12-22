import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection connect() {
        Path dbPath = Paths.get(System.getProperty("user.home"), "Desktop", "smart_campus.db");
        String url = "jdbc:sqlite:" + dbPath.toAbsolutePath();

        try {
            Connection conn = DriverManager.getConnection(url);
            System.out.println("Connected to smart_campus.db successfully!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        try (Connection conn = connect()) {
            if (conn != null) {
                System.out.println("Connection is ready to use.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}