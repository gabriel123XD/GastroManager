package main.java.gastromanager.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import main.java.gastromanager.session.AuthSession;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import main.java.gastromanager.enums.EmployeeRole;
import main.java.gastromanager.model.Employee;

public class AuthApiClient {

    private static final String API_URL =
            "http://127.0.0.1:8081/api/auth";

    private final HttpClient client =
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

    // LOGOWANIE PRZEZ AUTH SERVICE
    public Employee zalogujPracownika(
            String email,
            String haslo)
            throws IOException, InterruptedException {

    	AuthSession.wyloguj();
        JsonObject dane = new JsonObject();
        dane.addProperty("email", email);
        dane.addProperty("haslo", haslo);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/login"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        dane.toString()
                ))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 401) {
            return null;
        }

        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad Auth Service. HTTP: "
                + response.statusCode()
            );
        }

        JsonObject uzytkownik = JsonParser
                .parseString(response.body())
                .getAsJsonObject();


     // ODCZYTUJEMY TOKEN JWT
     if (!uzytkownik.has("token")
             || uzytkownik.get("token").isJsonNull()
             || uzytkownik.get("token").getAsString().isBlank()) {

         throw new IOException(
             "Auth Service nie zwrocil tokenu JWT!"
         );
     }

     // ZAPISUJEMY TOKEN W PAMIECI JAVAFX
     AuthSession.ustawToken(
         uzytkownik.get("token").getAsString()
     );

        return new Employee(
                uzytkownik.get("id").getAsInt(),
                uzytkownik.get("imie").getAsString(),
                uzytkownik.get("nazwisko").getAsString(),
                uzytkownik.get("email").getAsString(),
                null,
                EmployeeRole.valueOf(
                    uzytkownik.get("rola").getAsString()
                )
        );
    }

    // REJESTRACJA PRZEZ AUTH SERVICE
    public String zarejestrujPracownika(
            String imie,
            String nazwisko,
            String email,
            String haslo,
            String powtorzHaslo)
            throws IOException, InterruptedException {

        JsonObject dane = new JsonObject();

        dane.addProperty("imie", imie);
        dane.addProperty("nazwisko", nazwisko);
        dane.addProperty("email", email);
        dane.addProperty("haslo", haslo);
        dane.addProperty("powtorzHaslo", powtorzHaslo);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/register"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        dane.toString()
                ))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // REJESTRACJA ZAKONCZONA SUKCESEM
        if (response.statusCode() == 201) {
            return null;
        }

        // BLAD WALIDACJI LUB ZAJETY EMAIL
        if (response.statusCode() == 400) {

            JsonObject odpowiedz = JsonParser
                    .parseString(response.body())
                    .getAsJsonObject();

            return odpowiedz.get("komunikat").getAsString();
        }

        // POZOSTALE BLEDY SERWERA
        throw new IOException(
            "Blad rejestracji. HTTP: "
            + response.statusCode()
        );
    }

    // SPRAWDZANIE TOKENU JWT PRZEZ AUTH SERVICE
    public String sprawdzToken()
            throws IOException, InterruptedException {

        // Pobieramy token zapisany po logowaniu
        String token = AuthSession.pobierzToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                "Brak aktywnej sesji. Zaloguj sie ponownie."
            );
        }

        // Wysylamy token w naglowku Authorization
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/me"))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Token jest niewazny lub wygasl
        if (response.statusCode() == 401) {
            AuthSession.wyloguj();

            throw new IOException(
                "Sesja wygasla. Zaloguj sie ponownie."
            );
        }

        // Inny blad serwera lub brak uprawnien
        if (response.statusCode() != 200) {
            throw new IOException(
                "Blad weryfikacji JWT. HTTP: "
                + response.statusCode()
            );
        }

        // Odczytujemy role z odpowiedzi serwera
        JsonObject odpowiedz = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

        return odpowiedz.get("rola").getAsString();
    }

}
