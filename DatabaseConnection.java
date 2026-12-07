import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/canteen_db";

    private static final String USER = "root";

    public static Connection getConnection()
            throws SQLException {

        String password = System.getenv("CANTEEN_DB_PASSWORD");

        if (password == null) {
            throw new SQLException("Database password is not configured.");
        }

        return DriverManager.getConnection(URL, USER, password);
    }

    public static void main(String[] args) {

        try (Connection con = getConnection()) {

            System.out.println("Database Connected Successfully!");
            System.out.println("College Canteen Management System");
            System.out.println("MySQL Database: canteen_db");

        } catch (SQLException e) {

            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());
        }
    }
}
