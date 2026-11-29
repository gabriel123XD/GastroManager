
package main.java.gastromanager.repository;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import main.java.gastromanager.database.DatabaseManager;
import java.math.BigDecimal;

public class MenuRepository {

    public List<String[]> pobierzProdukty()
            throws SQLException {

        List<String[]> produkty = new ArrayList<>();

        String sql = """
                SELECT ID, NAZWA, OPIS, CENA, DOSTEPNY, KATEGORIA
        		FROM MENU_ITEMS
        		ORDER BY ID
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String[] produkt = {
                	    String.valueOf(rs.getInt("ID")),
                	    rs.getString("NAZWA"),
                	    rs.getString("OPIS"),
                	    rs.getBigDecimal("CENA").toPlainString(),
                	    rs.getInt("DOSTEPNY") == 1 ? "Tak" : "Nie",
                	    rs.getString("KATEGORIA")
                	};

                produkty.add(produkt);
            }
        }

        return produkty;
    }
    



	public void dodajProdukt(String nazwa, String opis,
	        BigDecimal cena, String kategoria) throws SQLException {
	
	    String sql = """
	        INSERT INTO MENU_ITEMS
	        (NAZWA, OPIS, CENA, DOSTEPNY, KATEGORIA)
	        VALUES (?, ?, ?, 1, ?)
	        """;
	
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setString(1, nazwa);
	        stmt.setString(2, opis);
	        stmt.setBigDecimal(3, cena);
	        stmt.setString(4, kategoria);
	
	        stmt.executeUpdate();
	    }
	}



	public boolean zmienDostepnosc(int id, boolean dostepny)
	        throws SQLException {
	
	    String sql =
	        "UPDATE MENU_ITEMS SET DOSTEPNY = ? WHERE ID = ?";
	
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setInt(1, dostepny ? 1 : 0);
	        stmt.setInt(2, id);
	
	        return stmt.executeUpdate() == 1;
	    }
	}


}
