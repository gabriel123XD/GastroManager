
package main.java.gastromanager.client;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import main.java.gastromanager.session.AuthSession;

public class SalesReportApiClient {

    private static final String API_URL =
            "http://127.0.0.1:8083/api/admin/reports/sales";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    // PRZYCHOD W DANYM MIESIACU
    public record Miesiac(
            String miesiac,
            long zamowienia,
            BigDecimal przychod
    ) {}

    // SPRZEDAZ KONKRETNEGO PRODUKTU
    public record Produkt(
            int id,
            String nazwa,
            String kategoria,
            long sztuki,
            BigDecimal przychod
    ) {}

    // PELNY RAPORT
    public record Raport(
            long liczbaZamowien,
            long zamowieniaZPozycjami,
            long sprzedaneSztuki,
            BigDecimal przychod,
            BigDecimal sredniKoszyk,
            List<Miesiac> miesiace,
            List<Produkt> produkty
    ) {}

    private String wymagajToken() throws IOException {

        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak sesji. Zaloguj sie ponownie."
            );
        }

        return token;
    }

    // POBIERANIE RAPORTU PRZEZ REST API
    public Raport pobierzRaport()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(30))
                .header(
                    "Authorization",
                    "Bearer " + wymagajToken()
                )
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        int status = response.statusCode();

        if (status == 401) {
            AuthSession.wyloguj();

            throw new IOException(
                "Sesja wygasla. Zaloguj sie ponownie."
            );
        }

        if (status == 403) {
            throw new IOException(
                "Brak uprawnien administratora."
            );
        }

        if (status != 200) {
            throw new IOException(
                "Blad pobierania raportu. HTTP: "
                + status
                + ". Odpowiedz: "
                + response.body().substring(
                    0,
                    Math.min(300, response.body().length())
                )
            );
        }

        JsonObject dane = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

        // MIESIACE
        List<Miesiac> miesiace = new ArrayList<>();

        JsonArray listaMiesiecy =
                dane.getAsJsonArray("miesiace");

        for (JsonElement element : listaMiesiecy) {

            JsonObject m = element.getAsJsonObject();

            miesiace.add(new Miesiac(
                m.get("miesiac").getAsString(),
                m.get("zamowienia").getAsLong(),
                m.get("przychod").getAsBigDecimal()
            ));
        }

        // PRODUKTY
        List<Produkt> produkty = new ArrayList<>();

        JsonArray listaProduktow =
                dane.getAsJsonArray("produkty");

        for (JsonElement element : listaProduktow) {

            JsonObject p = element.getAsJsonObject();

            produkty.add(new Produkt(
                p.get("id").getAsInt(),
                p.get("nazwa").getAsString(),
                p.get("kategoria").getAsString(),
                p.get("sztuki").getAsLong(),
                p.get("przychod").getAsBigDecimal()
            ));
        }

        return new Raport(
            dane.get("liczbaZamowien").getAsLong(),
            dane.get("zamowieniaZPozycjami").getAsLong(),
            dane.get("sprzedaneSztuki").getAsLong(),
            dane.get("przychod").getAsBigDecimal(),
            dane.get("sredniKoszyk").getAsBigDecimal(),
            miesiace,
            produkty
        );
    }
}
