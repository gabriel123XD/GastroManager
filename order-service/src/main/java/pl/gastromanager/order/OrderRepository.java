
package pl.gastromanager.order;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ZAPIS ZAMOWIENIA I JEGO PRODUKTOW
    @Transactional
    public int zapiszZamowienie(
            int idKlienta,
            Map<Integer, Integer> koszyk) {

        if (idKlienta <= 0 ||
                koszyk == null ||
                koszyk.isEmpty()) {

            throw new IllegalArgumentException(
                "Koszyk jest pusty lub brak klienta."
            );
        }

        // SPRAWDZAMY KOSZYK PRZED ZAPISEM
        for (var produkt : koszyk.entrySet()) {

            if (produkt.getKey() == null ||
                    produkt.getKey() <= 0 ||
                    produkt.getValue() == null ||
                    produkt.getValue() <= 0) {

                throw new IllegalArgumentException(
                    "Nieprawidlowy produkt lub ilosc."
                );
            }
        }

        String sqlOrder = """
            INSERT INTO ORDERS
            (USER_ID, DATA_ZAMOWIENIA, STATUS)
            VALUES (?, SYSTIMESTAMP, 'NEW')
            """;

        KeyHolder klucz = new GeneratedKeyHolder();

        jdbc.update(connection -> {

            PreparedStatement stmt =
                connection.prepareStatement(
                    sqlOrder,
                    new String[]{"ID"}
                );

            stmt.setInt(1, idKlienta);
            return stmt;

        }, klucz);

        Number numer = klucz.getKey();

        if (numer == null) {
            throw new IllegalStateException(
                "Nie udalo sie pobrac ID zamowienia."
            );
        }

        int idZamowienia = numer.intValue();

        String sqlItem = """
            INSERT INTO ORDER_ITEMS
            (ORDER_ID, MENU_ITEM_ID, ILOSC, CENA_JEDNOSTKOWA)
            SELECT ?, ID, ?, CENA
            FROM MENU_ITEMS
            WHERE ID = ? AND DOSTEPNY = 1
            """;

        for (var produkt : koszyk.entrySet()) {

            int zapisane = jdbc.update(
                sqlItem,
                idZamowienia,
                produkt.getValue(),
                produkt.getKey()
            );

            if (zapisane != 1) {
                throw new IllegalArgumentException(
                    "Produkt " + produkt.getKey()
                    + " jest niedostepny."
                );
            }
        }

        // TRANSAKCJA ZOSTANIE ZATWIERDZONA AUTOMATYCZNIE
        return idZamowienia;
    }

    // HISTORIA ZAMOWIEN KLIENTA
    public List<String[]> pobierzZamowieniaKlienta(
            int idKlienta) {

        String sql = """
            SELECT ID,
                   TO_CHAR(
                       DATA_ZAMOWIENIA,
                       'DD.MM.YYYY HH24:MI'
                   ) AS DATA,
                   STATUS
            FROM ORDERS
            WHERE USER_ID = ?
            ORDER BY DATA_ZAMOWIENIA DESC
            """;

        return jdbc.query(
            sql,
            (rs, rowNum) -> new String[] {
                String.valueOf(rs.getInt("ID")),
                rs.getString("DATA"),
                rs.getString("STATUS")
            },
            idKlienta
        );
    }
}
