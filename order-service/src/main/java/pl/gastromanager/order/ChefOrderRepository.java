
package pl.gastromanager.order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ChefOrderRepository {

    private final JdbcTemplate jdbc;

    public ChefOrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Pozycja(
            String nazwa,
            int ilosc
    ) {}

    public record Zamowienie(
            int id,
            String data,
            String status,
            List<Pozycja> pozycje
    ) {}

    // NAJNOWSZE 20 ZAMOWIEN Z KAZDEGO STATUSU
    public List<Zamowienie> pobierzZamowienia() {

        String sql = """
            WITH wybrane AS (
                SELECT
                    ID,
                    DATA_ZAMOWIENIA,
                    STATUS,
                    ROW_NUMBER() OVER (
                        PARTITION BY STATUS
                        ORDER BY DATA_ZAMOWIENIA DESC, ID DESC
                    ) AS RN
                FROM ORDERS
                WHERE STATUS IN (
                    'NEW',
                    'PENDING',
                    'PREPARING',
                    'READY'
                )
            )
            SELECT
                w.ID AS ZAMOWIENIE_ID,
                TO_CHAR(
                    w.DATA_ZAMOWIENIA,
                    'YYYY-MM-DD HH24:MI'
                ) AS DATA,
                w.STATUS,
                oi.ID AS POZYCJA_ID,
                oi.MENU_ITEM_ID,
                oi.ILOSC,
                m.NAZWA AS PRODUKT
            FROM wybrane w
            LEFT JOIN ORDER_ITEMS oi
                ON oi.ORDER_ID = w.ID
            LEFT JOIN MENU_ITEMS m
                ON m.ID = oi.MENU_ITEM_ID
            WHERE w.RN <= 20
            ORDER BY
                CASE w.STATUS
                    WHEN 'NEW' THEN 1
                    WHEN 'PENDING' THEN 2
                    WHEN 'PREPARING' THEN 3
                    WHEN 'READY' THEN 4
                END,
                w.DATA_ZAMOWIENIA DESC,
                w.ID DESC,
                oi.ID
            """;

        Map<Integer, Zamowienie> wynik =
                new LinkedHashMap<>();

        jdbc.query(sql, rs -> {

            int id = rs.getInt("ZAMOWIENIE_ID");

            Zamowienie zamowienie = wynik.get(id);

            if (zamowienie == null) {

                zamowienie = new Zamowienie(
                    id,
                    rs.getString("DATA"),
                    rs.getString("STATUS"),
                    new ArrayList<>()
                );

                wynik.put(id, zamowienie);
            }

            // Zamowienie moze nie miec pozycji.
            if (rs.getObject("POZYCJA_ID") != null) {

                String nazwa = rs.getString("PRODUKT");

                if (nazwa == null || nazwa.isBlank()) {
                    nazwa = "Produkt #"
                        + rs.getInt("MENU_ITEM_ID");
                }

                zamowienie.pozycje().add(
                    new Pozycja(
                        nazwa,
                        rs.getInt("ILOSC")
                    )
                );
            }
        });

        return List.copyOf(wynik.values());
    }

    // ZMIANA STATUSU TYLKO Z OCZEKIWANEGO
    // Zapobiega nadpisaniu zmian innego kucharza.
    public boolean zmienStatus(
            int id,
            String poprzedni,
            String nowy) {

        String sql = """
            UPDATE ORDERS
            SET STATUS = ?
            WHERE ID = ?
              AND STATUS = ?
            """;

        return jdbc.update(
            sql, nowy, id, poprzedni
        ) == 1;
    }
}
