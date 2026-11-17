
package main.java.gastromanager.controller;

import java.io.IOException;

import java.util.List;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import main.java.gastromanager.repository.EmployeeRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import main.java.gastromanager.enums.EmployeeRole;

public class AdminController {

    @FXML
    private BorderPane adminRoot;

    @FXML
    private VBox homePanel;

    @FXML
    private Label welcomeLabel;

    public void ustawAdministratora(String imie) {
        welcomeLabel.setText("Witaj, " + imie + "!");
    }

    @FXML
    private void pokazPulpit() {
        adminRoot.setCenter(homePanel);
    }


	@FXML
	private void pokazUzytkownikow() {
	
	    VBox panel = stworzWidok(
	        "Użytkownicy", "Lista wszystkich kont zapisanych w bazie Oracle"
	    );
	
	    TableView<String[]> tabela = new TableView<>();
	
	    String[] nazwyKolumn = {
	        "ID", "Imię", "Nazwisko", "E-mail", "Rola"
	    };
	
	    for (int i = 0; i < nazwyKolumn.length; i++) {
	
	        final int numerKolumny = i;
	        TableColumn<String[], String> kolumna =  new TableColumn<>(nazwyKolumn[i]);
	
	        kolumna.setCellValueFactory(dane ->
	            new ReadOnlyStringWrapper(
	                dane.getValue()[numerKolumny]
	            )
	        );
	        tabela.getColumns().add(kolumna);
	    }
	
	    tabela.setColumnResizePolicy(
	        TableView.CONSTRAINED_RESIZE_POLICY
	    );
	
	    tabela.setPlaceholder(
	        new Label("Wczytywanie użytkowników...")
	    );
	
	    VBox.setVgrow(tabela, Priority.ALWAYS);
	    

		Button zmienRole = new Button("Zmień rolę");
		
		zmienRole.setStyle(
		    "-fx-background-color: #334155;" +
		    "-fx-text-fill: white;" +
		    "-fx-padding: 10 20;" +
		    "-fx-cursor: hand;"
		);
		
		zmienRole.setOnAction(e -> zmienRoleUzytkownika(tabela));
		
		panel.getChildren().addAll(zmienRole, tabela);
		adminRoot.setCenter(panel);

	    Task<List<String[]>> zadanie = new Task<>() {
	        @Override
	        protected List<String[]> call() throws Exception {
	            EmployeeRepository repository =
	                    new EmployeeRepository();
	
	            return repository.pobierzListeUzytkownikow();
	        }
	    };
	
	    zadanie.setOnSucceeded(e -> {
	
	        tabela.getItems().setAll(zadanie.getValue());
	
	        tabela.setPlaceholder(
	            new Label("Brak użytkowników w bazie.")
	        );
	    });
	
	    zadanie.setOnFailed(e -> {
	
	        zadanie.getException().printStackTrace();
	
	        tabela.setPlaceholder(
	            new Label("Błąd pobierania użytkowników.")
	        );
	
	        Alert alert = new Alert(Alert.AlertType.ERROR);
	        alert.setTitle("Błąd bazy danych");
	        alert.setHeaderText(null);
	        alert.setContentText(
	            "Nie udało się pobrać listy użytkowników."
	        );
	        alert.showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}


    // Panel ról
    @FXML
    private void pokazRole() {
        adminRoot.setCenter(stworzWidok(
            "Role i uprawnienia",
            "Tutaj administrator będzie zmieniał role użytkowników."
        ));
    }

    // Panel ustawień
    @FXML
    private void pokazUstawienia() {
        adminRoot.setCenter(stworzWidok(
            "Ustawienia systemu",
            "Tutaj dodamy konfigurację aplikacji."
        ));
    }

    private VBox stworzWidok(String tytul, String opis) {

        VBox panel = new VBox(18);

        panel.setStyle(
            "-fx-background-color: #F4F6FA;" +
            "-fx-padding: 40;"
        );

        Label naglowek = new Label(tytul);
        naglowek.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1E293B;"
        );

        Label informacja = new Label(opis);
        informacja.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-text-fill: #64748B;"
        );

        panel.getChildren().addAll(naglowek, informacja);

        return panel;
    }

    // Wylogowanie
    @FXML
    private void wyloguj() {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/main/resources/gastromanager/view/login_panel.fxml"
                )
            );

            Parent root = loader.load();

            Stage stage = (Stage) adminRoot.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("GastroManager - Logowanie");
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Błąd");
            alert.setHeaderText(null);
            alert.setContentText(
                "Nie udało się wrócić do ekranu logowania."
            );
            alert.showAndWait();
        }
    }
    

    private void zmienRoleUzytkownika(TableView<String[]> tabela) {
	
	    String[] uzytkownik =
	            tabela.getSelectionModel().getSelectedItem();
	    if (uzytkownik == null) {
	        new Alert(
	            Alert.AlertType.WARNING,
	            "Najpierw wybierz użytkownika z tabeli!"
	        ).showAndWait();
	        return;
	    }
	
	    if (uzytkownik[4].equals("ADMIN")) {
	        new Alert(
	            Alert.AlertType.WARNING,
	            "Nie można zmieniać roli administratora!"
	        ).showAndWait();
	        return;
	    }
	
	    EmployeeRole obecnaRola =
	            EmployeeRole.valueOf(uzytkownik[4]);
	
	    ChoiceDialog<EmployeeRole> dialog = new ChoiceDialog<>(
	            obecnaRola,
	            EmployeeRole.values()
	    );
	
	    dialog.setTitle("Zmiana roli");
	    dialog.setHeaderText("Użytkownik: " + uzytkownik[3]);
	    dialog.setContentText("Wybierz nową rolę:");
	
	    Optional<EmployeeRole> wynik = dialog.showAndWait();
	
	    if (wynik.isEmpty() || wynik.get() == obecnaRola) {
	        return;
	    }
	
	    EmployeeRole nowaRola = wynik.get();
	    int id = Integer.parseInt(uzytkownik[0]);
	
	    Alert potwierdzenie = new Alert(
	            Alert.AlertType.CONFIRMATION,
	            "Czy zmienić rolę użytkownika na " + nowaRola + "?",
	            ButtonType.YES,
	            ButtonType.NO
	    );
	
	    if (potwierdzenie.showAndWait().orElse(ButtonType.NO)
	            != ButtonType.YES) {
	        return;
	    }
	
	    Task<Boolean> zadanie = new Task<>() {
	
	        @Override
	        protected Boolean call() throws Exception {
	
	            EmployeeRepository repository =
	                    new EmployeeRepository();
	
	            return repository.zmienRoleUzytkownika(id, nowaRola);
	        }
	    };
	
	    zadanie.setOnSucceeded(e -> {
	
	        if (zadanie.getValue()) {
	
	            uzytkownik[4] = nowaRola.name();
	            tabela.refresh();
	
	            new Alert(
	                Alert.AlertType.INFORMATION,
	                "Rola została pomyślnie zmieniona!"
	            ).showAndWait();
	
	        } else {
	            new Alert(
	                Alert.AlertType.WARNING,
	                "Nie udało się zmienić roli użytkownika."
	            ).showAndWait();
	        }
	    });
	
	    zadanie.setOnFailed(e -> {
	
	        zadanie.getException().printStackTrace();
	
	        new Alert(
	            Alert.AlertType.ERROR,
	            "Błąd podczas zapisywania roli w Oracle!"
	        ).showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}

}
