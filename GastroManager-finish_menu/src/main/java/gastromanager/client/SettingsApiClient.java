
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

    private static final String API_URL =
            "http://127.0.0.1:8082/api/admin/settings";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    public record Ustawienia(
            String nazwa,
            String adres,
            String telefon,
            String opis,
            Integer czasPrzygotowaniaMin
    ) {}

    private String pobierzToken() throws IOException {

        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak sesji. Zaloguj sie ponownie."
            );
        }

        return token;
    }

    private void sprawdzAutoryzacje(int status)
            throws IOException {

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
    }

    private String odczytajTekst(
            JsonObject obiekt, String pole) {

        JsonElement element = obiekt.get(pole);

        if (element == null || element.isJsonNull()) {
            return "";
        }

        return element.getAsString();
    }

    // POBIERANIE USTAWIEN
    public Ustawienia pobierzUstawienia()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .header(
                    "Authorization",
                    "Bearer " + pobierzToken()
                )
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        sprawdzAutoryzacje(response.statusCode());

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad pobierania ustawien. HTTP: "
                + response.statusCode()
            );
        }

        JsonObject dane = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

        return new Ustawienia(
            odczytajTekst(dane, "nazwa"),
            odczytajTekst(dane, "adres"),
            odczytajTekst(dane, "telefon"),
            odczytajTekst(dane, "opis"),
            dane.get("czasPrzygotowaniaMin").getAsInt()
        );
    }

    // ZAPISYWANIE USTAWIEN
    public void zapiszUstawienia(Ustawienia ustawienia)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();

        dane.addProperty("nazwa", ustawienia.nazwa());
        dane.addProperty("adres", ustawienia.adres());
        dane.addProperty("telefon", ustawienia.telefon());
        dane.addProperty("opis", ustawienia.opis());
        dane.addProperty(
            "czasPrzygotowaniaMin",
            ustawienia.czasPrzygotowaniaMin()
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header(
                    "Authorization",
                    "Bearer " + pobierzToken()
                )
                .PUT(
                    HttpRequest.BodyPublishers.ofString(
                        dane.toString()
                    )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        sprawdzAutoryzacje(response.statusCode());

        if (response.statusCode() == 400) {
            throw new IOException(
                "Nieprawidlowe dane restauracji."
            );
        }

        if (response.statusCode() != 204) {
            throw new IOException(
                "Blad zapisywania ustawien. HTTP: "
                + response.statusCode()
            );
        }
    }
}
