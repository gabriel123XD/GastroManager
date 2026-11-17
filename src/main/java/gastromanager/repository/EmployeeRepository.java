package main.java.gastromanager.repository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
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

        String sql = "SELECT 1 FROM APP_USERS WHERE EMAIL = ?";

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
                INSERT INTO APP_USERS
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
                FROM APP_USERS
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
    

	public List<String[]> pobierzListeUzytkownikow()
	        throws SQLException {
	
	    List<String[]> uzytkownicy = new ArrayList<>();
	
	    String sql = """
	            SELECT ID, IMIE, NAZWISKO, EMAIL, ROLE
	            FROM APP_USERS
	            ORDER BY ID
	            """;
	
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql);
	         ResultSet rs = stmt.executeQuery()) {
	
	        while (rs.next()) {
	
	            String[] uzytkownik = {
	                String.valueOf(rs.getInt("ID")),
	                rs.getString("IMIE"),
	                rs.getString("NAZWISKO"),
	                rs.getString("EMAIL"),
	                rs.getString("ROLE")
	            };
	
	            uzytkownicy.add(uzytkownik);
	        }
	    }
	
	    return uzytkownicy;
	}
	

	public boolean zmienRoleUzytkownika(
	        int id,
	        EmployeeRole nowaRola) throws SQLException {
		    String sql = """
		            UPDATE APP_USERS
		            SET ROLE = ?
		            WHERE ID = ?
		              AND ROLE <> 'ADMIN'
		            """;
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setString(1, nowaRola.name());
	        stmt.setInt(2, id);
	        return stmt.executeUpdate() == 1;
	    }
	}


    private String normalizujEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
