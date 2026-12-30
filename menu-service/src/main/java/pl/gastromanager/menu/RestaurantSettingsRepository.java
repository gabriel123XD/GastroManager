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

    public record Ustawienia(
            String nazwa,
            String adres,
            String telefon,
            String opis
    ) {}

    public Ustawienia pobierzUstawienia() {

        String sql = """
            SELECT NAZWA, ADRES, TELEFON, OPIS
            FROM RESTAURANT_SETTINGS
            WHERE ID = 1
            """;

        List<Ustawienia> wynik = jdbc.query(
            sql,
            (rs, row) -> new Ustawienia(
                rs.getString("NAZWA"),
                rs.getString("ADRES"),
                rs.getString("TELEFON"),
                rs.getString("OPIS")
            )
        );

        return wynik.isEmpty() ? null : wynik.get(0);
    }

    public boolean zapiszUstawienia(Ustawienia dane) {

        String sql = """
            UPDATE RESTAURANT_SETTINGS
            SET NAZWA = ?,
                ADRES = ?,
                TELEFON = ?,
                OPIS = ?
            WHERE ID = 1
            """;

        return jdbc.update(
            sql,
            dane.nazwa(),
            dane.adres(),
            dane.telefon(),
            dane.opis()
        ) == 1;
    }
}
