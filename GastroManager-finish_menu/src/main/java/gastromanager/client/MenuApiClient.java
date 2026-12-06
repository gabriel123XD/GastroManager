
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
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import main.java.gastromanager.session.AuthSession;

public class MenuApiClient {

    private static final String API_URL =
            "http://127.0.0.1:8082/api/menu";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    // POBIERANIE MENU PRZEZ REST
    public String pobierzMenu()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad pobierania menu. HTTP: "
                + response.statusCode()
            );
        }

        return response.body();
    }

    // PRODUKTY DO TABELI JAVAFX
    public List<String[]> pobierzProdukty()
            throws IOException, InterruptedException {

        JsonArray menu = JsonParser
                .parseString(pobierzMenu())
                .getAsJsonArray();

        List<String[]> produkty = new ArrayList<>();

        for (int i = 0; i < menu.size(); i++) {

            JsonObject produkt =
                    menu.get(i).getAsJsonObject();

            String opis = produkt.get("opis").isJsonNull()
                    ? ""
                    : produkt.get("opis").getAsString();

            String kategoria =
                    produkt.get("kategoria").isJsonNull()
                    ? ""
                    : produkt.get("kategoria").getAsString();

            produkty.add(new String[] {
                produkt.get("id").getAsString(),
                produkt.get("nazwa").getAsString(),
                opis,
                produkt.get("cena").getAsString(),
                produkt.get("dostepny").getAsBoolean()
                        ? "Tak" : "Nie",
                kategoria
            });
        }

        return produkty;
    }

    // POBIERANIE TOKENU ADMINISTRATORA
    private String wymagajToken()
            throws IOException {

        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak sesji. Zaloguj sie ponownie."
            );
        }

        return token;
    }

    // DODAWANIE PRODUKTU PRZEZ REST API
    public void dodajProdukt(
            String nazwa,
            String opis,
            BigDecimal cena,
            String kategoria)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();

        dane.addProperty("nazwa", nazwa);
        dane.addProperty("opis", opis);
        dane.addProperty("cena", cena);
        dane.addProperty("kategoria", kategoria);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header(
                    "Authorization",
                    "Bearer " + wymagajToken()
                )
                .POST(
                    HttpRequest.BodyPublishers.ofString(
                        dane.toString()
                    )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 201) {
            throw new IOException(
                "Nie udalo sie dodac produktu. HTTP: "
                + response.statusCode()
            );
        }
    }

    // ZMIANA DOSTEPNOSCI PRZEZ REST API
    public boolean zmienDostepnosc(
            int id,
            boolean dostepny)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();
        dane.addProperty("dostepny", dostepny);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                    API_URL + "/" + id + "/dostepnosc"
                ))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header(
                    "Authorization",
                    "Bearer " + wymagajToken()
                )
                .method(
                    "PATCH",
                    HttpRequest.BodyPublishers.ofString(
                        dane.toString()
                    )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 404) {
            return false;
        }

        if (response.statusCode() != 200) {
            throw new IOException(
                "Nie udalo sie zmienic dostepnosci. HTTP: "
                + response.statusCode()
            );
        }

        return true;
    }
}
