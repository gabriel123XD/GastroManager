
package pl.gastromanager.menu;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MenuRepository {

    private final JdbcTemplate jdbc;

    public MenuRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // POBIERANIE PRODUKTOW
    public List<MenuItem> pobierzProdukty() {

        String sql = """
            SELECT ID, NAZWA, OPIS, CENA, DOSTEPNY, KATEGORIA
            FROM MENU_ITEMS
            ORDER BY ID
            """;

        return jdbc.query(sql, (rs, rowNum) ->
            new MenuItem(
                rs.getInt("ID"),
                rs.getString("NAZWA"),
                rs.getString("OPIS"),
                rs.getBigDecimal("CENA"),
                rs.getInt("DOSTEPNY") == 1,
                rs.getString("KATEGORIA")
            )
        );
    }

    // DODAWANIE PRODUKTU
    public void dodajProdukt(
            String nazwa,
            String opis,
            BigDecimal cena,
            String kategoria) {

        String sql = """
            INSERT INTO MENU_ITEMS
            (NAZWA, OPIS, CENA, DOSTEPNY, KATEGORIA)
            VALUES (?, ?, ?, 1, ?)
            """;

        jdbc.update(
            sql,
            nazwa,
            opis,
            cena,
            kategoria
        );
    }

    // ZMIANA DOSTEPNOSCI PRODUKTU
    public boolean zmienDostepnosc(
            int id,
            boolean dostepny) {

        String sql = """
            UPDATE MENU_ITEMS
            SET DOSTEPNY = ?
            WHERE ID = ?
            """;

        int zmienioneWiersze = jdbc.update(
            sql,
            dostepny ? 1 : 0,
            id
        );

        return zmienioneWiersze == 1;
    }
}
