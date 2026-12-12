package main.java.gastromanager.controller;

import javafx.concurrent.Task;



import main.java.gastromanager.client.AuthApiClient;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.gastromanager.Main;

public class RegisterController {

    @FXML
    private TextField poleImie, poleNazwisko, poleMail;

    @FXML
    private PasswordField poleHaslo, polePowtorzHaslo;

    // Obsługa przycisku rejestracji

    @FXML
	private void handleRejestracja() {
	
	    // 1. Pobieranie danych z formularza
	    String imie = poleImie.getText().trim();
	    String nazwisko = poleNazwisko.getText().trim();
	    String email = poleMail.getText().trim();
	    String haslo = poleHaslo.getText();
	    String powtorzHaslo = polePowtorzHaslo.getText();
	


	    AuthApiClient authService = new AuthApiClient();
	    
	    Task<String> registerTask = new Task<>() {
	
	        @Override
	        protected String call() throws Exception {
	
	            return authService.zarejestrujPracownika(
	                    imie,
	                    nazwisko,
	                    email,
	                    haslo,
	                    powtorzHaslo
	            );
	        }
	    };
	
	    // 4. Obsługa wyniku rejestracji
	    registerTask.setOnSucceeded(e -> {
	
	        String blad = registerTask.getValue();
	
	        if (blad != null) {
	            pokazAlert(blad, Alert.AlertType.ERROR);
	            return;
	        }
	
	        pokazAlert(
	                "Rejestracja zakończona sukcesem!",
	                Alert.AlertType.INFORMATION
	        );
	
	        // Czyszczenie formularza
	        poleImie.clear();
	        poleNazwisko.clear();
	        poleMail.clear();
	        poleHaslo.clear();
	        polePowtorzHaslo.clear();
	    });
	
	    // 5. Obsługa błędów systemowych
	    registerTask.setOnFailed(e -> {
	
	        registerTask.getException().printStackTrace();
	
	        pokazAlert(

	        		"Nie udało się zarejestrować. Sprawdź połączenie z serwisem logowania!",
	                Alert.AlertType.ERROR
	        );
	    });
	
	    // 6. Uruchomienie rejestracji
	    Thread thread = new Thread(registerTask);
	    thread.setDaemon(true);
	    thread.start();
	}

	
	    @FXML
	    private void handleWroc() {
	
	        Main.loadScene(
	            "/main/resources/gastromanager/view/login_panel.fxml"
	        );
	    }
	
	    private void pokazAlert(String tresc,
	                            Alert.AlertType typ) {
	
	        Alert alert = new Alert(typ);
	        alert.setTitle("GastroManager");
	        alert.setHeaderText(null);
	        alert.setContentText(tresc);
	        alert.showAndWait();
	    }
	}
