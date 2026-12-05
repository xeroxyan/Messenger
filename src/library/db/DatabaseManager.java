package library.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens connections to the MySQL database.
 * Change USER and PASSWORD to match your local MySQL setup.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/library_db?useSSL=false";
    private static final String USER = "root";
    // each team member sets their own MySQL password here locally
    // and does not commit it to the repository
    private static final String PASSWORD = "your_password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }
}
