
package pl.gastromanager.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SalesReportRepository {

    private final JdbcTemplate jdbc;

    public SalesReportRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Miesiac(
            String miesiac,
            long zamowienia,
            BigDecimal przychod
    ) {}

    public record Produkt(
            int id,
            String nazwa,
            String kategoria,
            long sztuki,
            BigDecimal przychod
    ) {}

    public record Raport(
            long liczbaZamowien,
            long zamowieniaZPozycjami,
            long sprzedaneSztuki,
            BigDecimal przychod,
            BigDecimal sredniKoszyk,
            List<Miesiac> miesiace,
            List<Produkt> produkty
    ) {}

    private record PodsumowaniePozycji(
            long sprzedaneSztuki,
            long zamowieniaZPozycjami,
            BigDecimal przychod
    ) {}

    public Raport pobierzRaport() {

        // 1. WSZYSTKIE ZAMOWIENIA
        Long wszystkie = jdbc.queryForObject(
            "SELECT COUNT(*) FROM ORDERS",
            Long.class
        );

        long liczbaZamowien =
                wszystkie == null ? 0 : wszystkie;

        // 2. SUMA SPRZEDAZY I LICZBA SZTUK
        // Zakladamy, ze wszystkie zamowienia sa oplacone.
        PodsumowaniePozycji podsumowanie = jdbc.queryForObject(
            """
            SELECT
                NVL(SUM(oi.ILOSC), 0) AS SZTUKI,
                COUNT(DISTINCT o.ID) AS Z_POZYCJAMI,
                NVL(SUM(
                    oi.ILOSC * oi.CENA_JEDNOSTKOWA
                ), 0) AS PRZYCHOD
            FROM ORDERS o
            JOIN ORDER_ITEMS oi ON oi.ORDER_ID = o.ID
            """,
            (rs, row) -> new PodsumowaniePozycji(
                rs.getLong("SZTUKI"),
                rs.getLong("Z_POZYCJAMI"),
                rs.getBigDecimal("PRZYCHOD")
            )
        );

        BigDecimal przychod = podsumowanie.przychod();

        BigDecimal sredniKoszyk =
                liczbaZamowien == 0
                ? BigDecimal.ZERO
                : przychod.divide(
                    BigDecimal.valueOf(liczbaZamowien),
                    2,
                    RoundingMode.HALF_UP
                );

        // 3. PRZYCHODY WEDLUG MIESIECY
        List<Miesiac> miesiace = jdbc.query(
            """
            SELECT
                TO_CHAR(
                    TRUNC(o.DATA_ZAMOWIENIA, 'MM'),
                    'YYYY-MM'
                ) AS MIESIAC,

                COUNT(DISTINCT o.ID) AS ZAMOWIENIA,

                NVL(SUM(
                    oi.ILOSC * oi.CENA_JEDNOSTKOWA
                ), 0) AS PRZYCHOD

            FROM ORDERS o
            LEFT JOIN ORDER_ITEMS oi
                ON oi.ORDER_ID = o.ID

            GROUP BY TRUNC(o.DATA_ZAMOWIENIA, 'MM')
            ORDER BY TRUNC(o.DATA_ZAMOWIENIA, 'MM')
            """,
            (rs, row) -> new Miesiac(
                rs.getString("MIESIAC"),
                rs.getLong("ZAMOWIENIA"),
                rs.getBigDecimal("PRZYCHOD")
            )
        );

        // 4. WSZYSTKIE PRODUKTY WEDLUG KATEGORII
        // LEFT JOIN pozwala pokazac rowniez 0 sprzedanych sztuk.
        List<Produkt> produkty = jdbc.query(
            """
            SELECT
                m.ID AS ID,
                m.NAZWA AS NAZWA,
                NVL(m.KATEGORIA, 'INNE') AS KATEGORIA,

                NVL(SUM(oi.ILOSC), 0) AS SZTUKI,

                NVL(SUM(
                    oi.ILOSC * oi.CENA_JEDNOSTKOWA
                ), 0) AS PRZYCHOD

            FROM MENU_ITEMS m
            LEFT JOIN ORDER_ITEMS oi
                ON oi.MENU_ITEM_ID = m.ID

            GROUP BY m.ID, m.NAZWA, m.KATEGORIA
            ORDER BY m.KATEGORIA, m.NAZWA
            """,
            (rs, row) -> new Produkt(
                rs.getInt("ID"),
                rs.getString("NAZWA"),
                rs.getString("KATEGORIA"),
                rs.getLong("SZTUKI"),
                rs.getBigDecimal("PRZYCHOD")
            )
        );

        return new Raport(
            liczbaZamowien,
            podsumowanie.zamowieniaZPozycjami(),
            podsumowanie.sprzedaneSztuki(),
            przychod,
            sredniKoszyk,
            miesiace,
            produkty
        );
    }
}
