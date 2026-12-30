
package main.java.gastromanager.client;

import java.io.IOException;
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

public class ChefApiClient {

    private static final String API_URL =
            "http://127.0.0.1:8083/api/chef/orders";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    public record Pozycja(
            String nazwa,
            int ilosc
    ) {}

    public record Zamowienie(
            int id,
            String data,
            String status,
            List<Pozycja> pozycje
    ) {}

    private String token() throws IOException {

        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak sesji. Zaloguj sie ponownie."
            );
        }

        return token;
    }

    private void sprawdzStatus(int status)
            throws IOException {

        if (status == 401) {
            AuthSession.wyloguj();
            throw new IOException(
                "Sesja wygasla. Zaloguj sie ponownie."
            );
        }

        if (status == 403) {
            throw new IOException(
                "Brak uprawnien kucharza."
            );
        }
    }

    // POBIERANIE ZAMOWIEN DLA KUCHNI
    public List<Zamowienie> pobierzZamowienia()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(30))
                .header(
                    "Authorization",
                    "Bearer " + token()
                )
                .GET()
                .build();

        HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        sprawdzStatus(response.statusCode());

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad pobierania zamowien. HTTP: "
                + response.statusCode()
            );
        }

        JsonArray json = JsonParser
                .parseString(response.body())
                .getAsJsonArray();

        List<Zamowienie> zamowienia =
                new ArrayList<>();

        for (JsonElement element : json) {

            JsonObject dane = element.getAsJsonObject();

            List<Pozycja> pozycje =
                    new ArrayList<>();

            JsonArray lista =
                    dane.getAsJsonArray("pozycje");

            if (lista != null) {
                for (JsonElement pozycja : lista) {

                    JsonObject p =
                            pozycja.getAsJsonObject();

                    pozycje.add(new Pozycja(
                        p.get("nazwa").getAsString(),
                        p.get("ilosc").getAsInt()
                    ));
                }
            }

            zamowienia.add(new Zamowienie(
                dane.get("id").getAsInt(),
                dane.get("data").getAsString(),
                dane.get("status").getAsString(),
                pozycje
            ));
        }

        return zamowienia;
    }

    // ZMIANA STATUSU
    public void wykonajAkcje(int id, String akcja)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();
        dane.addProperty("akcja", akcja);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                    API_URL + "/" + id + "/status"
                ))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header(
                    "Authorization",
                    "Bearer " + token()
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

        sprawdzStatus(response.statusCode());

        if (response.statusCode() == 409) {
            throw new IOException(
                "Status zamowienia zostal juz zmieniony. "
                + "Odswiez liste."
            );
        }

        if (response.statusCode() != 204) {
            throw new IOException(
                "Blad zmiany statusu. HTTP: "
                + response.statusCode()
            );
        }
    }
}
