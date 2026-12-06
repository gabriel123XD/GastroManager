
package main.java.gastromanager.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import main.java.gastromanager.session.AuthSession;

public class OrderApiClient {

    private static final String API_URL =
            "http://127.0.0.1:8083/api/orders";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    // POBIERANIE TOKENU JWT
    private String pobierzToken() throws IOException {

        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak sesji. Zaloguj sie ponownie."
            );
        }

        return token;
    }

    // OBSLUGA BLEDOW AUTORYZACJI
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
                "Brak uprawnien do zamowien."
            );
        }
    }

    // SKLADANIE ZAMOWIENIA PRZEZ REST + JWT
    public int zapiszZamowienie(
            Map<Integer, Integer> koszyk)
            throws IOException, InterruptedException {

        if (koszyk == null || koszyk.isEmpty()) {
            throw new IOException("Koszyk jest pusty.");
        }

        JsonObject produkty = new JsonObject();

        for (var wpis : koszyk.entrySet()) {
            produkty.addProperty(
                String.valueOf(wpis.getKey()),
                wpis.getValue()
            );
        }

        JsonObject dane = new JsonObject();
        dane.add("koszyk", produkty);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header(
                    "Authorization",
                    "Bearer " + pobierzToken()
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

        sprawdzAutoryzacje(response.statusCode());

        if (response.statusCode() != 201) {
            throw new IOException(
                "Nie udalo sie zapisac zamowienia. HTTP: "
                + response.statusCode()
            );
        }

        JsonObject odpowiedz = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

        return odpowiedz.get("idZamowienia").getAsInt();
    }

    // HISTORIA ZAMOWIEN ZALOGOWANEGO KLIENTA
    public List<String[]> pobierzMojeZamowienia()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/my"))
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
                "Blad pobierania zamowien. HTTP: "
                + response.statusCode()
            );
        }

        JsonArray wynik = JsonParser
                .parseString(response.body())
                .getAsJsonArray();

        List<String[]> zamowienia = new ArrayList<>();

        for (JsonElement element : wynik) {

            JsonArray dane = element.getAsJsonArray();

            zamowienia.add(new String[] {
                dane.get(0).getAsString(),
                dane.get(1).getAsString(),
                dane.get(2).getAsString()
            });
        }

        return zamowienia;
    }
}
