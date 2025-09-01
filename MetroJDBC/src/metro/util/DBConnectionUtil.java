package metro.util;

import metro.exceptions.DatabaseConnectionException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnectionUtil {
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/javatraining";
    private static final String USER = "root";      // change as per DB
    private static final String PASSWORD = "admin"; // change as per DB

    public static Connection getConnection() throws DatabaseConnectionException {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Return the connection
            return DriverManager.getConnection(MYSQL_URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectionException("MySQL JDBC Driver not found", e);
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to connect to MySQL database", e);
        }
    }
}
