package main.java.gastromanager.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

import main.java.gastromanager.database.DatabaseManager;
import main.java.gastromanager.enums.EmployeeRole;
import main.java.gastromanager.model.Employee;

public class EmployeeRepository {

    public boolean czyEmailIstnieje(String email)
            throws SQLException {

        String sql = "SELECT 1 FROM EMPLOYEES WHERE EMAIL = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, normalizujEmail(email));

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void dodajPracownika(
            String imie,
            String nazwisko,
            String email,
            String passwordHash,
            EmployeeRole rola) throws SQLException {

        String sql = """
                INSERT INTO EMPLOYEES
                (IMIE, NAZWISKO, EMAIL, PASSWORD_HASH, ROLE)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, imie);
            stmt.setString(2, nazwisko);
            stmt.setString(3, normalizujEmail(email));
            stmt.setString(4, passwordHash);
            stmt.setString(5, rola.name());

            stmt.executeUpdate();
        }
    }

    public Employee znajdzPoEmail(String email)
            throws SQLException {

        String sql = """
                SELECT ID, IMIE, NAZWISKO,
                       EMAIL, PASSWORD_HASH, ROLE
                FROM EMPLOYEES
                WHERE EMAIL = ?
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, normalizujEmail(email));

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new Employee(
                            rs.getInt("ID"),
                            rs.getString("IMIE"),
                            rs.getString("NAZWISKO"),
                            rs.getString("EMAIL"),
                            rs.getString("PASSWORD_HASH"),
                            EmployeeRole.valueOf(rs.getString("ROLE"))
                    );
                }

                return null;
            }
        }
    }

    private String normalizujEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
