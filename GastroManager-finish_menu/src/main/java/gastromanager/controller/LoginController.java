package main.java.gastromanager.controller;

import main.java.gastromanager.Main;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.concurrent.Task;
import main.java.gastromanager.model.Employee;
import main.java.gastromanager.client.AuthApiClient;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField userText;

    @FXML
    private PasswordField passText;


	@FXML
	private void handleLogin(ActionEvent event) {

    
    String email = userText.getText().trim();
    String haslo = passText.getText();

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
    AuthApiClient authService = new AuthApiClient();

    // 5. Zadanie logowania w osobnym wątku

	Task<Employee> loginTask = new Task<>() {
	
	    @Override
	    protected Employee call() throws Exception {
	
	        // 1. Logowanie przez Auth Service
	        Employee pracownik = authService.zalogujPracownika(
	                email, haslo
	        );
	
	        // Niepoprawny e-mail lub haslo
	        if (pracownik == null) {
	            return null;
	        }
	
	        // 2. Wysylamy zapisany token JWT do /api/auth/me
	        String rolaZTokena = authService.sprawdzToken();
	
	        // 3. Sprawdzamy zgodnosc roli
	        if (!rolaZTokena.equals(
	                pracownik.getRola().name())) {
	
	            throw new IOException(
	                "Rola uzytkownika nie zgadza sie z tokenem JWT!"
	            );
	        }
	
	        // 4. Token zaakceptowany - mozemy otworzyc panel
	        return pracownik;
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


	switch (pracownik.getRola()) {
	
		//administrator ładowanie panelu
	    case ADMIN -> {
	        try {
	            FXMLLoader loader = new FXMLLoader(
	                getClass().getResource(
	                    "/main/resources/gastromanager/view/admin_panel.fxml"
	                )
	            );
	
	            Parent root = loader.load();
	
	            AdminController controller = loader.getController();
	            controller.ustawAdministratora(pracownik.getImie());
	

				Stage stage = (Stage) userText.getScene().getWindow();
				
				stage.setScene(new Scene(root));
				stage.setTitle("GastroManager - Panel administratora");
				stage.setMaximized(true);
				stage.show();	
	        } catch (IOException f) {
	            f.printStackTrace();
	            pokazAlertBlad(
	                "Błąd", "Nie udało się otworzyć panelu administratora!"
	            );
	        }
	    }
	    

		case CUSTOMER -> {
		    try {
		        FXMLLoader loader = new FXMLLoader(
		            getClass().getResource(
		                "/main/resources/gastromanager/view/customer_panel.fxml"
		            )
		        );
		
		        Parent root = loader.load();
		

				CustomerController controller = loader.getController();
				controller.ustawIdKlienta(pracownik.getId());


		        Stage stage = (Stage) userText.getScene().getWindow();
		
		        stage.setScene(new Scene(root));
		        stage.setTitle("GastroManager - Panel klienta");
		        stage.setMaximized(true);
		        stage.show();
		
		    } catch (IOException ee) {
		        ee.printStackTrace();
		
		        pokazAlertBlad(
		            "Błąd",
		            "Nie udało się otworzyć panelu klienta!"
		        );
		    }
		}
		

		case CHEF -> {
		    try {
		        FXMLLoader loader = new FXMLLoader(
		            getClass().getResource(
		                "/main/resources/gastromanager/view/chef_panel.fxml"
		            )
		        );
		
		        Parent root = loader.load();
		
		        Stage stage = (Stage) userText.getScene().getWindow();
		
		        stage.setScene(new Scene(root));
		        stage.setTitle("GastroManager - Panel kucharza");
		        stage.setMaximized(true);
		        stage.show();
		
		    } catch (IOException ex) {
		        ex.printStackTrace();
		
		        pokazAlertBlad(
		            "Błąd",
		            "Nie udało się otworzyć panelu kucharza!"
		        );
		    }
		}

	
	    default -> {
	        pokazAlert(
	            "Logowanie poprawne",
	            "Witaj, " + pracownik.getImie()
	            + " " + pracownik.getNazwisko()
	            + "\nTwoja rola: " + pracownik.getRola()
	        );
	    }
	}
      
    });

    loginTask.setOnFailed(e -> {

        loginTask.getException().printStackTrace();

        pokazAlertBlad("Błąd systemu", "Nie udało się połączyć z serwisem logowania!");
    });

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

  
    private void pokazAlert(String tytul, String tresc) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(tytul);
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }


    private void pokazAlertBlad(String tytul, String tresc) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(tytul);
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }
}
