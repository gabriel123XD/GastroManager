
package pl.gastromanager.auth.repository;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pl.gastromanager.auth.enums.EmployeeRole;
import pl.gastromanager.auth.model.Employee;

@Repository
public class EmployeeRepository {

    private final JdbcTemplate jdbc;

    public EmployeeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public enum WynikUsuwania {
        USUNIETY,
        NIE_ISTNIEJE,
        ADMIN_CHRONIONY,
        POWIAZANE_DANE
    }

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

    public boolean zmienRoleUzytkownika(
            int id,
            EmployeeRole nowaRola) {

        String sql = """
            UPDATE APP_USERS
            SET ROLE = ?
            WHERE ID = ?
              AND ROLE <> 'ADMIN'
            """;

        return jdbc.update(
            sql,
            nowaRola.name(),
            id
        ) == 1;
    }

    // USUWANIE UZYTKOWNIKA
    @Transactional
    public WynikUsuwania usunUzytkownika(int id) {

        List<String> role = jdbc.query(
            "SELECT ROLE FROM APP_USERS WHERE ID = ?",
            (rs, rowNum) -> rs.getString("ROLE"),
            id
        );

        if (role.isEmpty()) {
            return WynikUsuwania.NIE_ISTNIEJE;
        }

        if ("ADMIN".equalsIgnoreCase(role.get(0))) {
            return WynikUsuwania.ADMIN_CHRONIONY;
        }

        // Nie usuwamy uzytkownikow z historia zamowien
        Integer liczbaZamowien = jdbc.queryForObject(
            "SELECT COUNT(*) FROM ORDERS WHERE USER_ID = ?",
            Integer.class,
            id
        );

        if (liczbaZamowien != null && liczbaZamowien > 0) {
            return WynikUsuwania.POWIAZANE_DANE;
        }

        String sql = """
            DELETE FROM APP_USERS
            WHERE ID = ?
              AND ROLE <> 'ADMIN'
              AND NOT EXISTS (
                  SELECT 1
                  FROM ORDERS
                  WHERE USER_ID = ?
              )
            """;

        try {
            int usuniete = jdbc.update(sql, id, id);

            return usuniete == 1
                ? WynikUsuwania.USUNIETY
                : WynikUsuwania.POWIAZANE_DANE;

        } catch (DataIntegrityViolationException e) {
            // Inne powiazania w Oracle rowniez blokuja usuniecie
            return WynikUsuwania.POWIAZANE_DANE;
        }
    }

    private String normalizujEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
