package main.java.gastromanager.controller;

import java.io.IOException;


import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import main.java.gastromanager.client.SalesReportApiClient;
import javafx.scene.control.TextInputDialog;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import main.java.gastromanager.client.UserApiClient;
import main.java.gastromanager.client.SettingsApiClient;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import java.math.BigDecimal;
import java.util.Optional;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import main.java.gastromanager.enums.EmployeeRole;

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
	        "Podstawowe informacje o restauracji."
	    );
	
	    TextField nazwa = new TextField();
	    TextField adres = new TextField();
	    TextField telefon = new TextField();
	
	    TextArea opis = new TextArea();
	    opis.setWrapText(true);
	    opis.setPrefRowCount(3);
	
	    nazwa.setPrefWidth(450);
	
	    GridPane formularz = new GridPane();
	    formularz.setHgap(20);
	    formularz.setVgap(16);
	    formularz.setMaxWidth(780);
	
	    formularz.add(new Label("Nazwa restauracji:"), 0, 0);
	    formularz.add(nazwa, 1, 0);
	
	    formularz.add(new Label("Adres:"), 0, 1);
	    formularz.add(adres, 1, 1);
	
	    formularz.add(new Label("Telefon:"), 0, 2);
	    formularz.add(telefon, 1, 2);
	
	    formularz.add(new Label("Opis restauracji:"), 0, 3);
	    formularz.add(opis, 1, 3);
	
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
	
	    Label status = new Label("Wczytywanie danych...");
	    status.setStyle("-fx-text-fill: #64748B;");
	
	    panel.getChildren().addAll(formularz, zapisz, status);
	    adminRoot.setCenter(panel);
	
	    Task<SettingsApiClient.Ustawienia> pobieranie =
	            new Task<>() {
	
	        @Override
	        protected SettingsApiClient.Ustawienia call()
	                throws Exception {
	            return new SettingsApiClient().pobierzUstawienia();
	        }
	    };
	
	    pobieranie.setOnSucceeded(e -> {
	
	        SettingsApiClient.Ustawienia dane =
	                pobieranie.getValue();
	
	        nazwa.setText(dane.nazwa());
	        adres.setText(dane.adres());
	        telefon.setText(dane.telefon());
	        opis.setText(dane.opis());
	
	        zapisz.setDisable(false);
	        status.setText("Dane restauracji zostały wczytane.");
	    });
	
	    pobieranie.setOnFailed(e -> {
	        status.setText("Błąd pobierania danych.");
	
	        new Alert(
	            Alert.AlertType.ERROR,
	            "Nie udało się pobrać danych restauracji:\n"
	                + pobieranie.getException().getMessage()
	        ).showAndWait();
	    });
	
	    Thread odczyt = new Thread(pobieranie);
	    odczyt.setDaemon(true);
	    odczyt.start();
	
	    zapisz.setOnAction(e -> {
	
	        String n = nazwa.getText().trim();
	        String a = adres.getText().trim();
	        String t = telefon.getText().trim();
	        String o = opis.getText().trim();
	
	        if (n.isEmpty()
	                || n.length() > 100
	                || a.length() > 255
	                || t.length() > 30
	                || o.length() > 500) {
	
	            new Alert(
	                Alert.AlertType.WARNING,
	                "Sprawdź poprawność danych restauracji."
	            ).showAndWait();
	            return;
	        }
	
	        SettingsApiClient.Ustawienia dane =
	                new SettingsApiClient.Ustawienia(n, a, t, o);
	
	        zapisz.setDisable(true);
	        status.setText("Zapisywanie...");
	
	        Task<Void> zapisywanie = new Task<>() {
	
	            @Override
	            protected Void call() throws Exception {
	                new SettingsApiClient().zapiszUstawienia(dane);
	                return null;
	            }
	        };
	
	        zapisywanie.setOnSucceeded(event -> {
	            zapisz.setDisable(false);
	            status.setText("Ustawienia zapisane.");
	
	            new Alert(
	                Alert.AlertType.INFORMATION,
	                "Dane restauracji zostały zapisane!"
	            ).showAndWait();
	        });
	
	        zapisywanie.setOnFailed(event -> {
	            zapisz.setDisable(false);
	            status.setText("Błąd zapisywania.");
	
	            new Alert(
	                Alert.AlertType.ERROR,
	                zapisywanie.getException().getMessage()
	            ).showAndWait();
	        });
	
	        Thread zapis = new Thread(zapisywanie);
	        zapis.setDaemon(true);
	        zapis.start();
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

    VBox panel = stworzWidok(
        "Raporty sprzedaży",
        "Przychody miesięczne i analiza sprzedaży produktów."
    );

    Label status = new Label("Wczytywanie danych sprzedaży...");
    status.setStyle("-fx-text-fill: #64748B;");

    VBox zawartosc = new VBox(25);
    zawartosc.setFillWidth(true);

    panel.getChildren().addAll(status, zawartosc);

    ScrollPane przewijanie = new ScrollPane(panel);
    przewijanie.setFitToWidth(true);
    przewijanie.setHbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
    );

    przewijanie.setStyle(
        "-fx-background: #F4F6FA;" +
        "-fx-background-color: #F4F6FA;" +
        "-fx-border-color: transparent;"
    );

    adminRoot.setCenter(przewijanie);

    // DANE POBIERAMY PRZEZ REST, NIE BEZPOSREDNIO Z ORACLE
    Task<SalesReportApiClient.Raport> zadanie =
            new Task<>() {

        @Override
        protected SalesReportApiClient.Raport call()
                throws Exception {

            return new SalesReportApiClient()
                    .pobierzRaport();
        }
    };

    zadanie.setOnSucceeded(e -> {

        SalesReportApiClient.Raport raport =
                zadanie.getValue();

        status.setText("Dane sprzedaży zostały wczytane.");

        NumberFormat waluta =
                NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pl-PL")
                );

        // ===== 1. GLOWNE STATYSTYKI =====

        HBox statystyki = new HBox(14);

        statystyki.getChildren().addAll(
            kartaRaportu(
                "Łączny przychód",
                waluta.format(raport.przychod())
            ),
            kartaRaportu(
                "Liczba zamówień",
                String.valueOf(raport.liczbaZamowien())
            ),
            kartaRaportu(
                "Średnia wartość zamówienia",
                waluta.format(raport.sredniKoszyk())
            ),
            kartaRaportu(
                "Sprzedane sztuki",
                String.valueOf(raport.sprzedaneSztuki())
            )
        );

        for (javafx.scene.Node element :
                statystyki.getChildren()) {

            HBox.setHgrow(element, Priority.ALWAYS);
        }

        // ===== 2. PRZYCHODY MIESIECZNE =====

        Label tytulMiesiecy = naglowekRaportu(
            "Przychody miesięczne"
        );

        ChoiceBox<Integer> wyborRoku = new ChoiceBox<>();

        List<Integer> lata = raport.miesiace()
            .stream()
            .map(m -> Integer.parseInt(
                m.miesiac().substring(0, 4)
            ))
            .distinct()
            .sorted(Comparator.reverseOrder())
            .toList();

        if (lata.isEmpty()) {
            wyborRoku.getItems().add(
                LocalDate.now().getYear()
            );
        } else {
            wyborRoku.getItems().setAll(lata);
        }

        HBox pasekRoku = new HBox(
            12,
            new Label("Wybierz rok:"),
            wyborRoku
        );

        pasekRoku.setAlignment(Pos.CENTER_LEFT);

        CategoryAxis osMiesiecy = new CategoryAxis();
        NumberAxis osPrzychodow = new NumberAxis();

        osMiesiecy.setLabel("Miesiąc");
        osPrzychodow.setLabel("Przychód (zł)");

        BarChart<String, Number> wykres =
                new BarChart<>(
                    osMiesiecy,
                    osPrzychodow
                );

        wykres.setAnimated(false);
        wykres.setLegendVisible(false);
        wykres.setCategoryGap(12);
        wykres.setPrefHeight(360);

        Label podsumowanieRoku = new Label();
        podsumowanieRoku.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #334155;" +
            "-fx-font-size: 15px;"
        );

        String[] nazwyMiesiecy = {
            "Sty", "Lut", "Mar", "Kwi",
            "Maj", "Cze", "Lip", "Sie",
            "Wrz", "Paź", "Lis", "Gru"
        };

        Runnable aktualizujWykres = () -> {

            Integer rok = wyborRoku.getValue();

            if (rok == null) {
                return;
            }

            Map<Integer, BigDecimal> kwoty =
                    new HashMap<>();

            BigDecimal sumaRoku = BigDecimal.ZERO;

            for (SalesReportApiClient.Miesiac m :
                    raport.miesiace()) {

                int rokDanych = Integer.parseInt(
                    m.miesiac().substring(0, 4)
                );

                if (rokDanych != rok) {
                    continue;
                }

                int miesiac = Integer.parseInt(
                    m.miesiac().substring(5, 7)
                );

                kwoty.merge(
                    miesiac,
                    m.przychod(),
                    BigDecimal::add
                );

                sumaRoku = sumaRoku.add(
                    m.przychod()
                );
            }

            XYChart.Series<String, Number> seria =
                    new XYChart.Series<>();

            for (int i = 1; i <= 12; i++) {

                BigDecimal kwota = kwoty.getOrDefault(
                    i,
                    BigDecimal.ZERO
                );

                seria.getData().add(
                    new XYChart.Data<>(
                        nazwyMiesiecy[i - 1],
                        kwota.doubleValue()
                    )
                );
            }

            wykres.getData().setAll(seria);

            podsumowanieRoku.setText(
                "Przychód w roku " + rok + ": "
                + waluta.format(sumaRoku)
            );
        };

        wyborRoku.setOnAction(w ->
            aktualizujWykres.run()
        );

        wyborRoku.getSelectionModel().selectFirst();
        aktualizujWykres.run();

        // ===== 3. ANALIZA PRODUKTOW =====

        Label tytulProduktow = naglowekRaportu(
            "Sprzedaż produktów według kategorii"
        );

        ChoiceBox<String> wyborKategorii =
                new ChoiceBox<>();

        List<String> kategorie = raport.produkty()
            .stream()
            .map(SalesReportApiClient.Produkt::kategoria)
            .distinct()
            .sorted()
            .toList();

        wyborKategorii.getItems().setAll(kategorie);

        wyborKategorii.setConverter(
            new StringConverter<>() {

                @Override
                public String toString(String wartosc) {

                    if (wartosc == null) {
                        return "";
                    }

                    return switch (wartosc) {
                        case "DANIA_GLOWNE" -> "Dania główne";
                        case "PRZYSTAWKI" -> "Przystawki";
                        case "DESERY" -> "Desery";
                        case "NAPOJE" -> "Napoje";
                        default -> wartosc.replace('_', ' ');
                    };
                }

                @Override
                public String fromString(String tekst) {
                    return tekst;
                }
            }
        );

        ChoiceBox<String> wyborMiary =
                new ChoiceBox<>();

        wyborMiary.getItems().addAll(
            "Liczba sprzedanych sztuk",
            "Przychód"
        );

        wyborMiary.getSelectionModel().selectFirst();

        HBox filtry = new HBox(
            15,
            new Label("Kategoria:"),
            wyborKategorii,
            new Label("Porównaj według:"),
            wyborMiary
        );

        filtry.setAlignment(Pos.CENTER_LEFT);

        Label najlepszy = new Label();
        Label najslabszy = new Label();

        najlepszy.setWrapText(true);
        najslabszy.setWrapText(true);

        najlepszy.setStyle(
            "-fx-text-fill: #15803D;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;"
        );

        najslabszy.setStyle(
            "-fx-text-fill: #B45309;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 15px;"
        );

        VBox ranking = new VBox(12);
        ranking.setFillWidth(true);

        Runnable aktualizujRanking = () -> {

            String kategoria = wyborKategorii.getValue();

            if (kategoria == null) {
                return;
            }

            boolean wedlugSztuk =
                "Liczba sprzedanych sztuk".equals(
                    wyborMiary.getValue()
                );

            List<SalesReportApiClient.Produkt> lista =
                    new ArrayList<>();

            for (SalesReportApiClient.Produkt produkt :
                    raport.produkty()) {

                if (kategoria.equals(
                        produkt.kategoria())) {

                    lista.add(produkt);
                }
            }

            // SORTOWANIE OD NAJLEPSZEGO DO NAJGORSZEGO
            lista.sort((a, b) -> {

                int wynik;

                if (wedlugSztuk) {
                    wynik = Long.compare(
                        b.sztuki(),
                        a.sztuki()
                    );
                } else {
                    wynik = b.przychod()
                        .compareTo(a.przychod());
                }

                if (wynik != 0) {
                    return wynik;
                }

                return a.nazwa()
                    .compareToIgnoreCase(b.nazwa());
            });

            ranking.getChildren().clear();

            if (lista.isEmpty()) {

                najlepszy.setText("");
                najslabszy.setText("");

                ranking.getChildren().add(
                    new Label(
                        "Brak produktów w tej kategorii."
                    )
                );

                return;
            }

            SalesReportApiClient.Produkt pierwszy =
                    lista.get(0);

            SalesReportApiClient.Produkt ostatni =
                    lista.get(lista.size() - 1);

            najlepszy.setText(
                "Najlepiej sprzedający się: "
                + pierwszy.nazwa()
            );

            najslabszy.setText(
                "Najsłabiej sprzedający się: "
                + ostatni.nazwa()
            );

            double maksimum = wedlugSztuk
                ? pierwszy.sztuki()
                : pierwszy.przychod().doubleValue();

            for (int i = 0; i < lista.size(); i++) {

                SalesReportApiClient.Produkt p =
                        lista.get(i);

                Label nazwa = new Label(
                    (i + 1) + ". " + p.nazwa()
                );

                nazwa.setPrefWidth(230);
                nazwa.setWrapText(true);

                double wartosc = wedlugSztuk
                    ? p.sztuki()
                    : p.przychod().doubleValue();

                ProgressBar pasek = new ProgressBar(
                    maksimum > 0
                        ? wartosc / maksimum
                        : 0
                );

                pasek.setMaxWidth(Double.MAX_VALUE);
                pasek.setPrefWidth(200);

                HBox.setHgrow(
                    pasek,
                    Priority.ALWAYS
                );

                if (i == 0) {
                    pasek.setStyle(
                        "-fx-accent: #16A34A;"
                    );
                } else if (i == lista.size() - 1) {
                    pasek.setStyle(
                        "-fx-accent: #D97706;"
                    );
                } else {
                    pasek.setStyle(
                        "-fx-accent: #2563EB;"
                    );
                }

                Label wynik = new Label(
                    p.sztuki() + " szt.  |  "
                    + waluta.format(p.przychod())
                );

                wynik.setPrefWidth(210);

                HBox wiersz = new HBox(
                    15,
                    nazwa,
                    pasek,
                    wynik
                );

                wiersz.setAlignment(Pos.CENTER_LEFT);

                wiersz.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-padding: 14;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: #E2E8F0;" +
                    "-fx-border-radius: 8;"
                );

                ranking.getChildren().add(wiersz);
            }
        };

        wyborKategorii.setOnAction(d ->
            aktualizujRanking.run()
        );

        wyborMiary.setOnAction(g ->
            aktualizujRanking.run()
        );

        wyborKategorii.getSelectionModel().selectFirst();
        aktualizujRanking.run();

        // ===== 4. SKLADAMY CALY WIDOK =====

        zawartosc.getChildren().addAll(
            statystyki,
            tytulMiesiecy,
            pasekRoku,
            podsumowanieRoku,
            wykres,
            tytulProduktow,
            filtry,
            najlepszy,
            najslabszy,
            ranking
        );

        // OSTRZEZENIE O ZAMOWIENIACH BEZ PRODUKTOW
        if (raport.zamowieniaZPozycjami()
                < raport.liczbaZamowien()) {

            long brakujace =
                raport.liczbaZamowien()
                - raport.zamowieniaZPozycjami();

            Label ostrzezenie = new Label(
                "Uwaga: " + brakujace
                + " zamówień nie ma pozycji produktów. "
                + "Ich wartość nie jest uwzględniona "
                + "w przychodzie."
            );

            ostrzezenie.setWrapText(true);

            ostrzezenie.setStyle(
                "-fx-text-fill: #B45309;"
            );

            zawartosc.getChildren().add(
                ostrzezenie
            );
        }
    });

    zadanie.setOnFailed(e -> {

        zadanie.getException().printStackTrace();

        status.setText(
            "Nie udało się pobrać raportów sprzedaży."
        );

        new Alert(
            Alert.AlertType.ERROR,
            "Błąd raportów sprzedaży:\n"
            + zadanie.getException().getMessage()
        ).showAndWait();
    });

    Thread watek = new Thread(zadanie);
    watek.setDaemon(true);
    watek.start();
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

private VBox kartaRaportu(
        String tytul,
        String wartosc) {

    Label nazwa = new Label(tytul);

    nazwa.setStyle(
        "-fx-text-fill: #64748B;" +
        "-fx-font-size: 13px;"
    );

    Label liczba = new Label(wartosc);

    liczba.setWrapText(true);

    liczba.setStyle(
        "-fx-text-fill: #1E293B;" +
        "-fx-font-size: 21px;" +
        "-fx-font-weight: bold;"
    );

    VBox karta = new VBox(10, nazwa, liczba);

    karta.setMaxWidth(Double.MAX_VALUE);
    karta.setMinWidth(0);

    karta.setStyle(
        "-fx-background-color: white;" +
        "-fx-padding: 20;" +
        "-fx-background-radius: 10;" +
        "-fx-border-color: #E2E8F0;" +
        "-fx-border-radius: 10;"
    );

    return karta;
}

private Label naglowekRaportu(String tekst) {

    Label etykieta = new Label(tekst);

    etykieta.setStyle(
        "-fx-text-fill: #1E293B;" +
        "-fx-font-size: 22px;" +
        "-fx-font-weight: bold;"
    );

    return etykieta;
}



}
