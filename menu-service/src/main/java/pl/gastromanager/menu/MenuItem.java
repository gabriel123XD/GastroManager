package pl.gastromanager.menu;

import java.math.BigDecimal;

public record MenuItem(
    int id,
    String nazwa,
    String opis,
    BigDecimal cena,
    boolean dostepny,
    String kategoria
) {
}
