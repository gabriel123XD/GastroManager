package main.java.gastromanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    // Nawiązywanie połączenia z bazą Oracle
    public static Connection getConnection()
            throws SQLException {

        String url = System.getenv("GASTRO_DB_URL");
        String user = System.getenv("GASTRO_DB_USER");
        String password = System.getenv("GASTRO_DB_PASSWORD");

        if (url == null || user == null || password == null
                || url.isBlank() || user.isBlank()) {
            throw new SQLException(
                "Brak konfiguracji połączenia z Oracle."
            );
        }

        return DriverManager.getConnection(
                url, user, password
        );
    }
}
