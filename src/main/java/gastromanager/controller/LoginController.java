package main.java.gastromanager.controller;

import main.java.gastromanager.Main;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.concurrent.Task;
import main.java.gastromanager.model.Employee;
import main.java.gastromanager.service.AuthService;

public class LoginController {

    @FXML
    private TextField userText;

    @FXML
    private PasswordField passText;


@FXML
private void handleLogin(ActionEvent event) {

    // 1. Pobieramy dane z formularza
    String email = userText.getText().trim();
    String haslo = passText.getText();

    // 2. Sprawdzamy puste pola
    if (email.isEmpty() || haslo.isEmpty()) {
        pokazAlertBlad("Błąd logowania",
                "Pola e-mail i hasło nie mogą być puste!");
        return;
    }

    // 3. Sprawdzamy poprawność e-maila
    if (!email.matches(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

        pokazAlertBlad("Błąd logowania",
                "Podaj poprawny adres e-mail!");
        return;
    }

    // 4. Tworzymy serwis logowania
    AuthService authService = new AuthService();

    // 5. Zadanie logowania w osobnym wątku
    Task<Employee> loginTask = new Task<>() {

        @Override
        protected Employee call() throws Exception {

            return authService.zalogujPracownika(
                    email, haslo
            );
        }
    };

    // 6. Obsługa zakończenia logowania
    loginTask.setOnSucceeded(e -> {

        Employee pracownik = loginTask.getValue();

        if (pracownik == null) {

            pokazAlertBlad("Błąd logowania",
                    "Nieprawidłowy e-mail lub hasło!");
            return;
        }

        // Poprawne dane logowania
        pokazAlert("Logowanie poprawne",
                "Witaj, " + pracownik.getImie()
                + " " + pracownik.getNazwisko()
                + "\nTwoja rola: " + pracownik.getRola());

        // Tutaj później otworzymy panel
        // odpowiedni dla roli pracownika
    });

    // 7. Obsługa błędów połączenia z bazą
    loginTask.setOnFailed(e -> {

        loginTask.getException().printStackTrace();

        pokazAlertBlad("Błąd systemu",
                "Nie udało się połączyć z bazą danych!");
    });

    // 8. Uruchamiamy zadanie
    Thread thread = new Thread(loginTask);
    thread.setDaemon(true);
    thread.start();
}

    
	@FXML
	private void handleShowRegister() {
	
	    Main.loadScene(
	        "/main/resources/gastromanager/view/reje_panel.fxml"
	    );
	
	}

    // Wyświetlanie komunikatów informacyjnych
    private void pokazAlert(String tytul, String tresc) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(tytul);
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }

    // Wyświetlanie błędów
    private void pokazAlertBlad(String tytul, String tresc) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(tytul);
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }
}
