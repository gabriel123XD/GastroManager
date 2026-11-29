package main.java.gastromanager.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import main.java.gastromanager.database.DatabaseManager;

public class OrderRepository {

    public int zapiszZamowienie(int idKlienta,
            Map<Integer, Integer> koszyk, String status)
            throws SQLException {

        if (idKlienta <= 0 || koszyk == null || koszyk.isEmpty()) {
            throw new SQLException("Koszyk jest pusty lub brak klienta.");
        }

        String sqlOrder = """
            INSERT INTO ORDERS (USER_ID, DATA_ZAMOWIENIA, STATUS)
            VALUES (?, SYSTIMESTAMP, ?)
            """;

        String sqlItem = """
            INSERT INTO ORDER_ITEMS
            (ORDER_ID, MENU_ITEM_ID, ILOSC, CENA_JEDNOSTKOWA)
            SELECT ?, ID, ?, CENA
            FROM MENU_ITEMS
            WHERE ID = ? AND DOSTEPNY = 1
            """;

        try (Connection conn = DatabaseManager.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int idZamowienia;

                // Zapis zamówienia
                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlOrder, new String[]{"ID"})) {

                    stmt.setInt(1, idKlienta);
                    stmt.setString(2, status);
                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Brak ID zamówienia.");
                        }
                        idZamowienia = rs.getInt(1);
                    }
                }

                // Zapis produktów z koszyka
                try (PreparedStatement stmt =
                        conn.prepareStatement(sqlItem)) {

                    for (var produkt : koszyk.entrySet()) {

                        if (produkt.getValue() == null
                                || produkt.getValue() <= 0) {
                            throw new SQLException("Nieprawidłowa ilość.");
                        }

                        stmt.setInt(1, idZamowienia);
                        stmt.setInt(2, produkt.getValue());
                        stmt.setInt(3, produkt.getKey());

                        if (stmt.executeUpdate() != 1) {
                            throw new SQLException(
                                "Produkt jest niedostępny.");
                        }
                    }
                }

                conn.commit();
                return idZamowienia;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }
    

public List<String[]> pobierzZamowieniaKlienta(int idKlienta)
        throws SQLException {

    List<String[]> zamowienia = new ArrayList<>();

    String sql = """
        SELECT ID,
               TO_CHAR(DATA_ZAMOWIENIA, 'DD.MM.YYYY HH24:MI') AS DATA,
               STATUS
        FROM ORDERS
        WHERE USER_ID = ?
        ORDER BY DATA_ZAMOWIENIA DESC
        """;

    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, idKlienta);

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                zamowienia.add(new String[] {
                    String.valueOf(rs.getInt("ID")),
                    rs.getString("DATA"),
                    rs.getString("STATUS")
                });
            }
        }
    }

    return zamowienia;
}

}
