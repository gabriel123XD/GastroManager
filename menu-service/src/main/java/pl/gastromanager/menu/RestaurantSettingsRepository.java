
package pl.gastromanager.menu;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RestaurantSettingsRepository {

    private final JdbcTemplate jdbc;

    public RestaurantSettingsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // MODEL USTAWIEN RESTAURACJI
    public record Ustawienia(
            String nazwa,
            String adres,
            String telefon,
            String opis,
            Integer czasPrzygotowaniaMin
    ) {}

    // POBIERANIE USTAWIEN Z ORACLE
    public Ustawienia pobierzUstawienia() {
    	
    	
        String sql = """
            SELECT NAZWA,
                   ADRES,
                   TELEFON,
                   OPIS,
                   CZAS_PRZYGOTOWANIA_MIN
            FROM RESTAURANT_SETTINGS
            WHERE ID = 1
            """;

        List<Ustawienia> wynik = jdbc.query(
            sql,
            (rs, rowNum) -> new Ustawienia(
                rs.getString("NAZWA"),
                rs.getString("ADRES"),
                rs.getString("TELEFON"),
                rs.getString("OPIS"),
                rs.getInt("CZAS_PRZYGOTOWANIA_MIN")
            )
        );

        return wynik.isEmpty() ? null : wynik.get(0);
    }

    // ZAPISYWANIE USTAWIEN W ORACLE
    public boolean zapiszUstawienia(Ustawienia dane) {

        String sql = """
            UPDATE RESTAURANT_SETTINGS
            SET NAZWA = ?,
                ADRES = ?,
                TELEFON = ?,
                OPIS = ?,
                CZAS_PRZYGOTOWANIA_MIN = ?
            WHERE ID = 1
            """;

        int zmienioneWiersze = jdbc.update(
            sql,
            dane.nazwa(),
            dane.adres(),
            dane.telefon(),
            dane.opis(),
            dane.czasPrzygotowaniaMin()
        );

        return zmienioneWiersze == 1;
    }
}
