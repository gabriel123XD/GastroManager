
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

import main.java.gastromanager.enums.EmployeeRole;
import main.java.gastromanager.session.AuthSession;

public class UserApiClient {

    private static final String API_URL =
            "http://127.0.0.1:8081/api/admin/users";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    private String pobierzToken() throws IOException {

        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak sesji. Zaloguj sie ponownie."
            );
        }

        return token;
    }

    private void sprawdzStatus(int status) throws IOException {

        if (status == 401) {
            AuthSession.wyloguj();

            throw new IOException(
                "Sesja wygasla. Zaloguj sie ponownie."
            );
        }

        if (status == 403) {
            throw new IOException(
                "Brak uprawnien lub operacja jest zabroniona."
            );
        }
    }

    // POBIERANIE UZYTKOWNIKOW
    public List<String[]> pobierzListeUzytkownikow()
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

        sprawdzStatus(response.statusCode());

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad pobierania uzytkownikow. HTTP: "
                + response.statusCode()
            );
        }

        JsonArray wynik = JsonParser
                .parseString(response.body())
                .getAsJsonArray();

        List<String[]> uzytkownicy = new ArrayList<>();

        for (JsonElement element : wynik) {

            JsonArray dane = element.getAsJsonArray();

            String[] uzytkownik = new String[5];

            for (int i = 0; i < 5; i++) {
                uzytkownik[i] = dane.get(i).getAsString();
            }

            uzytkownicy.add(uzytkownik);
        }

        return uzytkownicy;
    }

    // ZMIANA ROLI
    public boolean zmienRoleUzytkownika(
            int id,
            EmployeeRole nowaRola)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();
        dane.addProperty("rola", nowaRola.name());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                    API_URL + "/" + id + "/rola"
                ))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header(
                    "Authorization",
                    "Bearer " + pobierzToken()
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

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad zmiany roli. HTTP: "
                + response.statusCode()
            );
        }

        return Boolean.parseBoolean(
            response.body().trim()
        );
    }

    // USUWANIE UZYTKOWNIKA PRZEZ AUTH-SERVICE
    public boolean usunUzytkownika(int id)
            throws IOException, InterruptedException {

        if (id <= 0) {
            throw new IOException(
                "Nieprawidlowe ID uzytkownika."
            );
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/" + id))
                .timeout(Duration.ofSeconds(15))
                .header(
                    "Authorization",
                    "Bearer " + pobierzToken()
                )
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        int status = response.statusCode();

        if (status == 204) {
            return true;
        }

        if (status == 404) {
            return false;
        }

        if (status == 409) {
            throw new IOException(
                "Nie mozna usunac konta, poniewaz ma "
                + "powiazane zamowienia lub inne dane."
            );
        }

        sprawdzStatus(status);

        throw new IOException(
            "Nie udalo sie usunac uzytkownika. HTTP: "
            + status
        );
    }
}
