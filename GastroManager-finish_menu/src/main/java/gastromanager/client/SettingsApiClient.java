package main.java.gastromanager.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import main.java.gastromanager.session.AuthSession;

public class SettingsApiClient {

    private static final String BASE =
            "http://127.0.0.1:8082";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    public record Ustawienia(
            String nazwa,
            String adres,
            String telefon,
            String opis
    ) {}

    private String token() throws IOException {
        String wartosc = AuthSession.pobierzToken();

        if (wartosc == null || wartosc.isBlank()) {
            throw new IOException("Zaloguj sie ponownie.");
        }

        return wartosc;
    }

    private void sprawdzStatus(int status) throws IOException {
        if (status == 401) {
            AuthSession.wyloguj();
            throw new IOException("Sesja wygasla.");
        }

        if (status == 403) {
            throw new IOException("Brak uprawnien administratora.");
        }
    }

    private String tekst(JsonObject dane, String pole) {
        JsonElement element = dane.get(pole);

        return element == null || element.isJsonNull()
                ? ""
                : element.getAsString();
    }

    private Ustawienia odczytaj(String json) {
        JsonObject dane = JsonParser.parseString(json)
                .getAsJsonObject();

        return new Ustawienia(
            tekst(dane, "nazwa"),
            tekst(dane, "adres"),
            tekst(dane, "telefon"),
            tekst(dane, "opis")
        );
    }

    // PUBLICZNE DANE DLA KLIENTA
    public Ustawienia pobierzPubliczneDane()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/restaurant"))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
            request, HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                "Nie udalo sie pobrac danych restauracji. HTTP: "
                + response.statusCode()
            );
        }

        return odczytaj(response.body());
    }

    // ODCZYT DLA ADMINISTRATORA
    public Ustawienia pobierzUstawienia()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/admin/settings"))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + token())
                .GET()
                .build();

        HttpResponse<String> response = client.send(
            request, HttpResponse.BodyHandlers.ofString()
        );

        sprawdzStatus(response.statusCode());

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad pobierania ustawien. HTTP: "
                + response.statusCode()
            );
        }

        return odczytaj(response.body());
    }

    // ZAPIS PRZEZ ADMINISTRATORA
    public void zapiszUstawienia(Ustawienia ustawienia)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();
        dane.addProperty("nazwa", ustawienia.nazwa());
        dane.addProperty("adres", ustawienia.adres());
        dane.addProperty("telefon", ustawienia.telefon());
        dane.addProperty("opis", ustawienia.opis());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/api/admin/settings"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token())
                .PUT(HttpRequest.BodyPublishers.ofString(
                    dane.toString()
                ))
                .build();

        HttpResponse<String> response = client.send(
            request, HttpResponse.BodyHandlers.ofString()
        );

        sprawdzStatus(response.statusCode());

        if (response.statusCode() != 204) {
            throw new IOException(
                "Nie udalo sie zapisac ustawien. HTTP: "
                + response.statusCode()
            );
        }
    }
}
