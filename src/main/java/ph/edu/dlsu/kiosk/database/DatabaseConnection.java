package ph.edu.dlsu.kiosk.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private DatabaseConnection() {}

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    Database.URL,
                    Database.USERNAME,
                    Database.PASSWORD
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}