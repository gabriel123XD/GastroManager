package pl.gastromanager.auth.repository;

import java.util.List;
import java.util.Locale;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import pl.gastromanager.auth.enums.EmployeeRole;
import pl.gastromanager.auth.model.Employee;

@Repository
public class EmployeeRepository {

    private final JdbcTemplate jdbc;

    public EmployeeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // SPRAWDZANIE CZY EMAIL ISTNIEJE
    public boolean czyEmailIstnieje(String email) {

        String sql = """
            SELECT COUNT(*)
            FROM APP_USERS
            WHERE EMAIL = ?
            """;

        Integer liczba = jdbc.queryForObject(
            sql,
            Integer.class,
            normalizujEmail(email)
        );

        return liczba != null && liczba > 0;
    }

    // DODAWANIE NOWEGO UZYTKOWNIKA
    public void dodajPracownika(
            String imie,
            String nazwisko,
            String email,
            String passwordHash,
            EmployeeRole rola) {

        String sql = """
            INSERT INTO APP_USERS
            (IMIE, NAZWISKO, EMAIL, PASSWORD_HASH, ROLE)
            VALUES (?, ?, ?, ?, ?)
            """;

        jdbc.update(
            sql,
            imie,
            nazwisko,
            normalizujEmail(email),
            passwordHash,
            rola.name()
        );
    }

    // WYSZUKIWANIE UZYTKOWNIKA PO EMAILU
    public Employee znajdzPoEmail(String email) {

        String sql = """
            SELECT ID, IMIE, NAZWISKO,
                   EMAIL, PASSWORD_HASH, ROLE
            FROM APP_USERS
            WHERE EMAIL = ?
            """;

        List<Employee> wynik = jdbc.query(
            sql,
            (rs, rowNum) -> new Employee(
                rs.getInt("ID"),
                rs.getString("IMIE"),
                rs.getString("NAZWISKO"),
                rs.getString("EMAIL"),
                rs.getString("PASSWORD_HASH"),
                EmployeeRole.valueOf(
                    rs.getString("ROLE")
                )
            ),
            normalizujEmail(email)
        );

        return wynik.isEmpty() ? null : wynik.get(0);
    }

    // LISTA UZYTKOWNIKOW DLA ADMINISTRATORA
    public List<String[]> pobierzListeUzytkownikow() {

        String sql = """
            SELECT ID, IMIE, NAZWISKO, EMAIL, ROLE
            FROM APP_USERS
            ORDER BY ID
            """;

        return jdbc.query(sql, (rs, rowNum) ->
            new String[] {
                String.valueOf(rs.getInt("ID")),
                rs.getString("IMIE"),
                rs.getString("NAZWISKO"),
                rs.getString("EMAIL"),
                rs.getString("ROLE")
            }
        );
    }

    // ZMIANA ROLI UZYTKOWNIKA
    public boolean zmienRoleUzytkownika(
            int id,
            EmployeeRole nowaRola) {

        String sql = """
            UPDATE APP_USERS
            SET ROLE = ?
            WHERE ID = ?
              AND ROLE <> 'ADMIN'
            """;

        int zmienioneWiersze = jdbc.update(
            sql,
            nowaRola.name(),
            id
        );

        return zmienioneWiersze == 1;
    }

    // NORMALIZACJA ADRESU EMAIL
    private String normalizujEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
