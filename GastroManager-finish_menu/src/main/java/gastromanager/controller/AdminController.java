package main.java.gastromanager.controller;

import java.io.IOException;

import java.util.List;
import javafx.scene.control.TextInputDialog;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import main.java.gastromanager.client.UserApiClient;
import javafx.fxml.FXML;
import main.java.gastromanager.client.SettingsApiClient;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import java.math.BigDecimal;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import main.java.gastromanager.enums.EmployeeRole;
import javafx.scene.control.ChoiceDialog;

import main.java.gastromanager.session.AuthSession;

import main.java.gastromanager.client.MenuApiClient;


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
		
		// przycisk usuwania
		Button usun = new Button("Usuń użytkownika");
		
		usun.setStyle(
		    "-fx-background-color: #DC2626;" +
		    "-fx-text-fill: white;" +
		    "-fx-padding: 10 20;" +
		    "-fx-background-radius: 5;" +
		    "-fx-cursor: hand;"
		);
		
		usun.setOnAction(e -> usunUzytkownika(tabela, usun));

		HBox przyciski = new HBox(10, zmienRole, usun);		
		panel.getChildren().addAll(przyciski, tabela);
		adminRoot.setCenter(panel);


	    Task<List<String[]>> zadanie = new Task<>() {
	        @Override
	        protected List<String[]> call() throws Exception {

	        	return new UserApiClient().pobierzListeUzytkownikow();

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


	private void usunUzytkownika(
	        TableView<String[]> tabela,
	        Button przycisk) {
	
	    String[] uzytkownik =
	            tabela.getSelectionModel().getSelectedItem();
	
	    if (uzytkownik == null) {
	        new Alert(
	            Alert.AlertType.WARNING,
	            "Najpierw wybierz użytkownika z tabeli!"
	        ).showAndWait();
	        return;
	    }
	
	    if ("ADMIN".equalsIgnoreCase(uzytkownik[4])) {
	        new Alert(
	            Alert.AlertType.WARNING,
	            "Nie można usuwać kont administratorów!"
	        ).showAndWait();
	        return;
	    }
	
	    int id = Integer.parseInt(uzytkownik[0]);
	
	    String imie = uzytkownik[1];
	    String nazwisko = uzytkownik[2];
	
	    Alert potwierdzenie = new Alert(
	        Alert.AlertType.CONFIRMATION,
	        "Czy na pewno chcesz usunąć użytkownika:\n\n"
	        + imie + " " + nazwisko
	        + "\n" + uzytkownik[3]
	        + "\n\nTej operacji nie można cofnąć!",
	        ButtonType.YES,
	        ButtonType.NO
	    );
	
	    potwierdzenie.setTitle("Usuwanie użytkownika");
	    potwierdzenie.setHeaderText(
	        "Potwierdzenie usunięcia konta"
	    );
	
	    if (potwierdzenie.showAndWait()
	            .orElse(ButtonType.NO) != ButtonType.YES) {
	        return;
	    }
	
	    przycisk.setDisable(true);
	
	    Task<Boolean> zadanie = new Task<>() {
	
	        @Override
	        protected Boolean call() throws Exception {
	            return new UserApiClient().usunUzytkownika(id);
	        }
	    };
	
	    zadanie.setOnSucceeded(e -> {
	
	        przycisk.setDisable(false);
	
	        if (zadanie.getValue()) {
	
	            new Alert(
	                Alert.AlertType.INFORMATION,
	                "Użytkownik został pomyślnie usunięty!"
	            ).showAndWait();
	
	        } else {
	
	            new Alert(
	                Alert.AlertType.WARNING,
	                "Użytkownik już nie istnieje."
	            ).showAndWait();
	        }
	
	        // Ponownie pobieramy aktualna liste z API
	        pokazUzytkownikow();
	    });
	
	    zadanie.setOnFailed(e -> {
	
	        przycisk.setDisable(false);
	
	        zadanie.getException().printStackTrace();
	
	        new Alert(
	            Alert.AlertType.ERROR,
	            "Nie udało się usunąć użytkownika:\n"
	            + zadanie.getException().getMessage()
	        ).showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}


    // Panel ustawień

	@FXML
	private void pokazUstawienia() {
	
	    VBox panel = stworzWidok(
	        "Ustawienia systemu",
	        "Dane restauracji i domyślny czas przygotowania."
	    );
	
	    TextField nazwa = new TextField();
	    TextField adres = new TextField();
	    TextField telefon = new TextField();
	
	    TextArea opis = new TextArea();
	    opis.setPrefRowCount(3);
	    opis.setWrapText(true);
	
	    TextField czas = new TextField();
	
	    nazwa.setPromptText("Nazwa restauracji");
	    adres.setPromptText("Adres restauracji");
	    telefon.setPromptText("Telefon kontaktowy");
	    opis.setPromptText("Opis restauracji");
	    czas.setPromptText("Czas w minutach, np. 30");
	
	    nazwa.setPrefWidth(450);
	
	    GridPane formularz = new GridPane();
	    formularz.setHgap(20);
	    formularz.setVgap(15);
	    formularz.setMaxWidth(780);
	
	    formularz.add(new Label("Nazwa restauracji:"), 0, 0);
	    formularz.add(nazwa, 1, 0);
	
	    formularz.add(new Label("Adres:"), 0, 1);
	    formularz.add(adres, 1, 1);
	
	    formularz.add(new Label("Telefon:"), 0, 2);
	    formularz.add(telefon, 1, 2);
	
	    formularz.add(new Label("Opis restauracji:"), 0, 3);
	    formularz.add(opis, 1, 3);
	
	    formularz.add(new Label("Czas przygotowania (min):"), 0, 4);
	    formularz.add(czas, 1, 4);
	
	    Button zapisz = new Button("Zapisz ustawienia");
	
	    zapisz.setStyle(
	        "-fx-background-color: #16A34A;" +
	        "-fx-text-fill: white;" +
	        "-fx-font-weight: bold;" +
	        "-fx-padding: 12 25;" +
	        "-fx-background-radius: 8;" +
	        "-fx-cursor: hand;"
	    );
	
	    zapisz.setDisable(true);
	
	    Label status = new Label("Wczytywanie ustawień...");
	    status.setStyle("-fx-text-fill: #64748B;");
	
	    panel.getChildren().addAll(
	        formularz,
	        zapisz,
	        status
	    );
	
	    adminRoot.setCenter(panel);
	
	    // POBIERANIE USTAWIEN PRZEZ REST
	    Task<SettingsApiClient.Ustawienia> pobieranie =
	            new Task<>() {
	
	        @Override
	        protected SettingsApiClient.Ustawienia call()
	                throws Exception {
	
	            return new SettingsApiClient()
	                    .pobierzUstawienia();
	        }
	    };
	
	    pobieranie.setOnSucceeded(e -> {
	
	        SettingsApiClient.Ustawienia dane =
	                pobieranie.getValue();
	
	        nazwa.setText(dane.nazwa());
	        adres.setText(dane.adres());
	        telefon.setText(dane.telefon());
	        opis.setText(dane.opis());
	
	        czas.setText(
	            String.valueOf(dane.czasPrzygotowaniaMin())
	        );
	
	        zapisz.setDisable(false);
	        status.setText("Ustawienia zostały wczytane.");
	    });
	
	    pobieranie.setOnFailed(e -> {
	
	        pobieranie.getException().printStackTrace();
	
	        status.setText("Nie udało się wczytać ustawień.");
	
	        new Alert(
	            Alert.AlertType.ERROR,
	            "Błąd pobierania ustawień:\n"
	                + pobieranie.getException().getMessage()
	        ).showAndWait();
	    });
	
	    Thread watekOdczytu = new Thread(pobieranie);
	    watekOdczytu.setDaemon(true);
	    watekOdczytu.start();
	
	    // ZAPISYWANIE USTAWIEN
	    zapisz.setOnAction(e -> {
	
	        String nowaNazwa = nazwa.getText().trim();
	        String nowyAdres = adres.getText().trim();
	        String nowyTelefon = telefon.getText().trim();
	        String nowyOpis = opis.getText().trim();
	
	        int minuty;
	
	        try {
	            minuty = Integer.parseInt(czas.getText().trim());
	
	        } catch (NumberFormatException ex) {
	
	            new Alert(
	                Alert.AlertType.WARNING,
	                "Czas przygotowania musi być liczbą całkowitą."
	            ).showAndWait();
	
	            return;
	        }
	
	        if (nowaNazwa.isEmpty()
	                || nowaNazwa.length() > 100
	                || nowyAdres.length() > 255
	                || nowyTelefon.length() > 30
	                || nowyOpis.length() > 500
	                || minuty < 1
	                || minuty > 240) {
	
	            new Alert(
	                Alert.AlertType.WARNING,
	                "Sprawdź dane restauracji.\n"
	                + "Czas przygotowania: od 1 do 240 minut."
	            ).showAndWait();
	
	            return;
	        }
	
	        SettingsApiClient.Ustawienia dane =
	                new SettingsApiClient.Ustawienia(
	                    nowaNazwa,
	                    nowyAdres,
	                    nowyTelefon,
	                    nowyOpis,
	                    minuty
	                );
	
	        zapisz.setDisable(true);
	        status.setText("Zapisywanie ustawień...");
	
	        Task<Void> zapisywanie = new Task<>() {
	
	            @Override
	            protected Void call() throws Exception {
	
	                new SettingsApiClient()
	                        .zapiszUstawienia(dane);
	
	                return null;
	            }
	        };
	
	        zapisywanie.setOnSucceeded(event -> {
	
	            zapisz.setDisable(false);
	            status.setText("Ustawienia zapisane.");
	
	            new Alert(
	                Alert.AlertType.INFORMATION,
	                "Ustawienia restauracji zostały zapisane!"
	            ).showAndWait();
	        });
	
	        zapisywanie.setOnFailed(event -> {
	
	            zapisz.setDisable(false);
	            status.setText("Błąd zapisywania ustawień.");
	
	            zapisywanie.getException().printStackTrace();
	
	            new Alert(
	                Alert.AlertType.ERROR,
	                "Nie udało się zapisać ustawień:\n"
	                + zapisywanie.getException().getMessage()
	            ).showAndWait();
	        });
	
	        Thread watekZapisu = new Thread(zapisywanie);
	        watekZapisu.setDaemon(true);
	        watekZapisu.start();
	    });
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

			AuthSession.wyloguj();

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
	

			return new UserApiClient().zmienRoleUzytkownika(
			    id,
			    nowaRola
			);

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
    


	@FXML
	private void pokazMenu() {
	    VBox panel = stworzWidok(
	        "Zarządzanie menu",
	        "Lista produktów restauracji pobierana z bazy Oracle"
	    );
	

	    TableView<String[]> tabela = new TableView<>();
	
	    String[] kolumny = {
	        "ID", "Nazwa", "Opis", "Cena (zł)", "Dostępny"
	    };
	
	    for (int i = 0; i < kolumny.length; i++) {
	
	        final int indeks = i;
	
	        TableColumn<String[], String> kolumna =
	                new TableColumn<>(kolumny[i]);
	
	        kolumna.setCellValueFactory(dane ->
	            new ReadOnlyStringWrapper(
	                dane.getValue()[indeks]
	            )
	        );
	
	        tabela.getColumns().add(kolumna);
	    }
	
	    tabela.setColumnResizePolicy(
	        TableView.CONSTRAINED_RESIZE_POLICY
	    );
	
	    tabela.setPlaceholder(
	        new Label("Ładowanie produktów...")
	    );
	
	    VBox.setVgrow(tabela, Priority.ALWAYS);
	
	    // Przycisk odświeżania
	    Button odswiez = new Button("Odśwież menu");
	
	    odswiez.setStyle(
	        "-fx-background-color: #334155;" +
	        "-fx-text-fill: white;" +
	        "-fx-padding: 10 20;" +
	        "-fx-cursor: hand;"
	    );
	    odswiez.setOnAction(e -> pokazMenu());
		Button dostepnosc = new Button("Zmień dostępność");
		
		dostepnosc.setStyle(
		    "-fx-background-color: #2563EB;" +
		    "-fx-text-fill: white;" +
		    "-fx-padding: 10 20;" +
		    "-fx-cursor: hand;"
		);
		
		dostepnosc.setOnAction(e -> zmienDostepnosc(tabela));
		

		Button dodaj = new Button("Dodaj produkt");
		
		dodaj.setStyle(
		    "-fx-background-color: #16A34A;" +
		    "-fx-text-fill: white;" +
		    "-fx-padding: 10 20;"
		);
		
		dodaj.setOnAction(e -> dodajNowyProdukt());
		
		HBox przyciski = new HBox(10, odswiez, dostepnosc, dodaj);

		
		panel.getChildren().addAll(przyciski, tabela);
		adminRoot.setCenter(panel);



		Task<List<String[]>> zadanie = new Task<>() {
		
		    @Override
		    protected List<String[]> call() throws Exception {
		
		        MenuApiClient apiClient =
		                new MenuApiClient();
		
		        return apiClient.pobierzProdukty();
		    }
		};


	

	    zadanie.setOnSucceeded(e -> {
	
	        tabela.getItems().setAll(zadanie.getValue());
	
	        tabela.setPlaceholder(
	            new Label("Brak produktów w menu.")
	        );
	    });
	

	    zadanie.setOnFailed(e -> {
	
	        zadanie.getException().printStackTrace();
	
	        tabela.setPlaceholder(
	            new Label("Nie udało się pobrać produktów.")
	        );
	
	        Alert alert = new Alert(Alert.AlertType.ERROR);
	
	        alert.setTitle("Błąd bazy danych");
	        alert.setHeaderText(null);
	        alert.setContentText(
	            "Nie udało się pobrać menu z Oracle."
	        );
	
	        alert.showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}

	
	@FXML
	private void pokazRaporty() {
	    adminRoot.setCenter(stworzWidok(
	        "Raporty sprzedaży",
	        "Tutaj wyświetlimy statystyki zamówień i sprzedaży."
	    ));
	}


	private void zmienDostepnosc(TableView<String[]> tabela) {
	
	    String[] produkt =
	            tabela.getSelectionModel().getSelectedItem();
	
	    if (produkt == null) {
	        new Alert(
	            Alert.AlertType.WARNING,
	            "Najpierw zaznacz produkt!"
	        ).showAndWait();
	        return;
	    }
	
	    int id = Integer.parseInt(produkt[0]);
	
	    boolean nowaDostepnosc = produkt[4].equals("Nie");
	
	    Task<Boolean> zadanie = new Task<>() {
	
	        @Override
	        protected Boolean call() throws Exception {
	
	            MenuApiClient api = new MenuApiClient();
	
	            return api.zmienDostepnosc(
	                id,
	                nowaDostepnosc
	            );
	        }
	    };
	
	    zadanie.setOnSucceeded(e -> {
	
	        if (zadanie.getValue()) {
	
	            // Odswiezamy tabele po zmianie
	            pokazMenu();
	
	            new Alert(
	                Alert.AlertType.INFORMATION,
	                "Dostępność produktu została zmieniona!"
	            ).showAndWait();
	
	        } else {
	
	            new Alert(
	                Alert.AlertType.WARNING,
	                "Nie znaleziono produktu."
	            ).showAndWait();
	        }
	    });
	
	    zadanie.setOnFailed(e -> {
	
	        zadanie.getException().printStackTrace();
	
	        new Alert(
	            Alert.AlertType.ERROR,
	            "Błąd zmiany dostępności przez Menu Service:\n"
	                + zadanie.getException().getMessage()
	        ).showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}
	
		

	private String pobierzPole(String pytanie) {
	
	    TextInputDialog dialog = new TextInputDialog();
	    dialog.setTitle("Dodawanie produktu");
	    dialog.setHeaderText("Nowy produkt");
	    dialog.setContentText(pytanie);
	
	    return dialog.showAndWait().orElse(null);
	}
	
	private void dodajNowyProdukt() {
	
		ChoiceDialog<String> wybor = new ChoiceDialog<>(
		    "DANIA_GLOWNE",
		    "PRZYSTAWKI",
		    "DANIA_GLOWNE",
		    "DESERY",
		    "NAPOJE"
		);
		
		wybor.setTitle("Dodawanie produktu");
		wybor.setHeaderText("Wybierz kategorię produktu");
		
		String kategoria = wybor.showAndWait().orElse(null);
		
		if (kategoria == null) return;

	    String nazwa = pobierzPole("Nazwa produktu:");
	    if (nazwa == null) return;
	
	    String opis = pobierzPole("Opis produktu:");
	    if (opis == null) return;
	
	    String cenaTekst = pobierzPole("Cena (np. 29,90):");
	    if (cenaTekst == null) return;
	
	    nazwa = nazwa.trim();
	    opis = opis.trim();
	    cenaTekst = cenaTekst.trim();
	
	    if (nazwa.isEmpty() || nazwa.length() > 100
	            || opis.length() > 255
	            || !cenaTekst.matches("\\d{1,8}([.,]\\d{1,2})?")) {
	
	        new Alert(Alert.AlertType.WARNING,
	                "Sprawdź nazwę, opis i cenę produktu.")
	                .showAndWait();
	        return;
	    }
	
	    BigDecimal cena = new BigDecimal(
	            cenaTekst.replace(',', '.')
	    );
	
	    if (cena.compareTo(BigDecimal.ZERO) <= 0) {
	        new Alert(Alert.AlertType.WARNING,
	                "Cena musi być większa od zera.")
	                .showAndWait();
	        return;
	    }
	
	    // Zapis danych do Oracle
	    String finalNazwa = nazwa;
	    String finalOpis = opis;
	
	    Task<Void> zadanie = new Task<>() {
	
	        @Override
	        protected Void call() throws Exception {
	

			new MenuApiClient().dodajProdukt(
			    finalNazwa,
			    finalOpis,
			    cena,
			    kategoria
			);

	
	            return null;
	        }
	    };
	
	    zadanie.setOnSucceeded(e -> pokazMenu());
	
	    zadanie.setOnFailed(e -> {
	        zadanie.getException().printStackTrace();
	
	        new Alert(Alert.AlertType.ERROR,
	                "Nie udało się dodać produktu.")
	                .showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}



}
