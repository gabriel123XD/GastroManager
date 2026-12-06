package main.java.gastromanager.session;

public final class AuthSession {

    // Token przechowywany tylko w pamieci aplikacji
    private static String token;

    private AuthSession() {
        // Nie tworzymy obiektow tej klasy
    }

    // ZAPIS TOKENU PO ZALOGOWANIU
    public static synchronized void ustawToken(String nowyToken) {

        if (nowyToken == null || nowyToken.isBlank()) {
            throw new IllegalArgumentException(
                "Token JWT nie moze byc pusty!"
            );
        }

        token = nowyToken;
    }

    // POBIERANIE TOKENU DO ZADAN HTTP
    public static synchronized String pobierzToken() {
        return token;
    }

    // USUWANIE TOKENU PRZY WYLOGOWANIU
    public static synchronized void wyloguj() {
        token = null;
    }
}
