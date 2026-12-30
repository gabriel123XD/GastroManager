
package main.java.gastromanager.controller;

import java.math.BigDecimal;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import java.util.function.Consumer;
import main.java.gastromanager.client.MenuApiClient;
import java.util.Map;
import java.util.HashMap;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main.java.gastromanager.session.AuthSession;
import main.java.gastromanager.client.OrderApiClient;
import main.java.gastromanager.client.SettingsApiClient;
import main.java.gastromanager.enums.OrderStatus;
public class CustomerController {

    @FXML
    private BorderPane customerRoot;

    @FXML
    private VBox homePanel;
    
	@FXML
	private Label restaurantHeaderName;
	
	@FXML
	private Label restaurantHeroName;
	
	@FXML
	private Label footerRestaurantName;
	
	@FXML
	private Label footerContact;
	
	@FXML
	private Label footerDescription;
	
	// WYWOLYWANE PO WCZYTANIU WIDOKU
	@FXML
	private void initialize() {
	    wczytajDaneRestauracji();
	}
	
	private void wczytajDaneRestauracji() {
	
	    Task<SettingsApiClient.Ustawienia> zadanie =
	            new Task<>() {
	
	        @Override
	        protected SettingsApiClient.Ustawienia call()
	                throws Exception {
	            return new SettingsApiClient()
	                    .pobierzPubliczneDane();
	        }
	    };
	
	    zadanie.setOnSucceeded(e -> {
	
	        SettingsApiClient.Ustawienia dane =
	                zadanie.getValue();
	
	        String nazwa = dane.nazwa();
	
	        if (nazwa == null || nazwa.isBlank()) {
	            nazwa = "GastroManager";
	        }
	
	        restaurantHeaderName.setText(nazwa);
	        restaurantHeroName.setText(nazwa.toUpperCase(
	            java.util.Locale.forLanguageTag("pl-PL")
	        ));
	
	        footerRestaurantName.setText(nazwa);
	
	        String adres = dane.adres() == null
	                ? "" : dane.adres().trim();
	
	        String telefon = dane.telefon() == null
	                ? "" : dane.telefon().trim();
	
	        String kontakt = String.join(
	            "  •  ",
	            java.util.stream.Stream.of(adres, telefon)
	                .filter(s -> !s.isBlank())
	                .toList()
	        );
	
	        footerContact.setText(kontakt);
	        footerContact.setVisible(!kontakt.isBlank());
	        footerContact.setManaged(!kontakt.isBlank());
	
	        String opis = dane.opis() == null
	                ? "" : dane.opis().trim();
	
	        footerDescription.setText(opis);
	        footerDescription.setVisible(!opis.isBlank());
	        footerDescription.setManaged(!opis.isBlank());
	
	        if (customerRoot.getScene() != null
	                && customerRoot.getScene().getWindow()
	                        instanceof javafx.stage.Stage stage) {
	
	            stage.setTitle(nazwa + " - Panel klienta");
	        }
	    });
	
	    zadanie.setOnFailed(e -> {
	        // Zachowujemy nazwe z FXML jako awaryjna.
	        zadanie.getException().printStackTrace();
	    });
	
	    Thread watek = new Thread(zadanie);
	    watek.setDaemon(true);
	    watek.start();
	}

    
    private int liczbaProduktow = 0;
    private BigDecimal sumaKoszyka = BigDecimal.ZERO;
    private Map<Integer, Integer> koszykProdukty = new HashMap<>();
    private int idKlienta;
    

	public void ustawIdKlienta(int id) {
	    this.idKlienta = id;
	}

    private final NumberFormat waluta =
            NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pl-PL")
            );

    // OTWIERANIE MENU
    @FXML
    private void pokazMenu() {

        VBox panel = new VBox(25);

        panel.setStyle(
            "-fx-background-color: #0D0F14;" +
            "-fx-padding: 35 45;"
        );

        // PRZYCISK POWROTU
        Button powrot = new Button("← Powrót");

        powrot.setStyle(
            "-fx-background-color: #292D37;" +
            "-fx-text-fill: white;" +
            "-fx-padding: 12 22;" +
            "-fx-background-radius: 9;" +
            "-fx-cursor: hand;"
        );

        powrot.setOnAction(e ->
            customerRoot.setCenter(homePanel)
        );

        // KOSZYK
        Label koszyk = new Label(tekstKoszyka());

        koszyk.setStyle(
            "-fx-background-color: #252932;" +
            "-fx-text-fill: white;" +
            "-fx-padding: 13 20;" +
            "-fx-background-radius: 10;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;"
        );

        Region odstep = new Region();
        HBox.setHgrow(odstep, Priority.ALWAYS);

        HBox pasek = new HBox(
            15, powrot, odstep, koszyk
        );

        pasek.setAlignment(Pos.CENTER_LEFT);

		
		Button zamow = new Button("Złóż zamówienie");
		
		zamow.setStyle(
		    "-fx-background-color: #DC2626;" +
		    "-fx-text-fill: white;" +
		    "-fx-font-weight: bold;" +
		    "-fx-padding: 13 20;" +
		    "-fx-background-radius: 10;" +
		    "-fx-cursor: hand;"
		);
		
		zamow.setOnAction(e -> zlozZamowienie(koszyk));
		
		pasek.getChildren().add(zamow);


        // GLOWNY BANER
        Label napis = new Label("NASZE MENU");

        napis.setStyle(
            "-fx-text-fill: #FF4D4F;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        Label tytul = new Label(
            "Masz ochotę na coś dobrego?"
        );

        tytul.setWrapText(true);

        tytul.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 31px;" +
            "-fx-font-weight: bold;"
        );

        Label opis = new Label(
            "Odkryj nasze dania i wybierz coś dla siebie."
        );

        opis.setWrapText(true);

        opis.setStyle(
            "-fx-text-fill: #A1A1AA;" +
            "-fx-font-size: 15px;"
        );

        VBox baner = new VBox(
            13, napis, tytul, opis
        );

        baner.setStyle(
            "-fx-background-color: #1A1D25;" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: #5B252B;" +
            "-fx-border-radius: 16;" +
            "-fx-padding: 35;"
        );

        // NAGLOWEK PRODUKTOW
        Label naglowek = new Label(
            "Wybierz swoje ulubione dania"
        );

        naglowek.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;"
        );

        // KONTENER NA KARTY PRODUKTOW
        FlowPane produkty = new FlowPane();

        produkty.setHgap(20);
        produkty.setVgap(20);

        produkty.getChildren().add(
            new Label("Wczytywanie menu...")
        );

        panel.getChildren().addAll(
            pasek, baner, naglowek, produkty
        );

        // PRZEWIJANIE
        ScrollPane scroll = new ScrollPane(panel);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        scroll.setStyle(
            "-fx-background-color: #0D0F14;" +
            "-fx-background: #0D0F14;" +
            "-fx-border-color: transparent;"
        );

        customerRoot.setCenter(scroll);

        // POBIERANIE PRODUKTOW Z ORACLE
        Task<List<String[]>> zadanie = new Task<>() {

            @Override
            protected List<String[]> call()
                    throws Exception {


			MenuApiClient apiClient =
			        new MenuApiClient();
			
			return apiClient.pobierzProdukty()
			    .stream()
			    .filter(p -> "Tak".equals(p[4]))
			    .toList();

            }
        };


		zadanie.setOnSucceeded(e -> {
		
		    List<String[]> lista = zadanie.getValue();
		    
		
		    String styl = "-fx-background-color: #292D37;" +
		                   "-fx-text-fill: white;" +
		                   "-fx-padding: 12 20;" +
		                   "-fx-background-radius: 9;" +
		                   "-fx-cursor: hand;";
		
		    String czerwony = styl.replace("#292D37", "#DC2626");
		
		    // Filtrowanie produktów
		    Consumer<String> pokaz = kategoria -> {
		
		        produkty.getChildren().clear();
		
		        for (String[] produkt : lista) {
		            if (kategoria.equals(produkt[5])) {
		                produkty.getChildren().add(
		                    stworzKarte(produkt, koszyk)
		                );
		            }
		        }
		
		        if (produkty.getChildren().isEmpty()) {
		            Label brak = new Label(
		                "Brak produktów w tej kategorii."
		            );
		            brak.setStyle("-fx-text-fill: white;");
		            produkty.getChildren().add(brak);
		        }
		    };
		
		    // Główne kategorie
		    Button jedzenie = new Button("Jedzenie");
		    Button napoje = new Button("Napoje");
		
		    jedzenie.setStyle(czerwony);
		    napoje.setStyle(styl);
		
		    HBox sekcje = new HBox(10, jedzenie, napoje);
		
		    // Podkategorie jedzenia
		    HBox podkategorie = new HBox(10);
		
		    String[][] kategorie = {
		        {"Przystawki", "PRZYSTAWKI"},
		        {"Dania główne", "DANIA_GLOWNE"},
		        {"Desery", "DESERY"}
		    };
		
		    for (String[] kat : kategorie) {
		
		        Button przycisk = new Button(kat[0]);
		        przycisk.setStyle(styl);
		
		        przycisk.setOnAction(event ->
		            pokaz.accept(kat[1])
		        );
		
		        podkategorie.getChildren().add(przycisk);
		    }
		
		    // Przełączanie między jedzeniem i napojami
		    jedzenie.setOnAction(event -> {
		
		        podkategorie.setVisible(true);
		        podkategorie.setManaged(true);
		
		        jedzenie.setStyle(czerwony);
		        napoje.setStyle(styl);
		
		        pokaz.accept("DANIA_GLOWNE");
		    });
		
		    napoje.setOnAction(event -> {
		
		        podkategorie.setVisible(false);
		        podkategorie.setManaged(false);
		
		        jedzenie.setStyle(styl);
		        napoje.setStyle(czerwony);
		
		        pokaz.accept("NAPOJE");
		    });
		
		    panel.getChildren().add(3, sekcje);
		    panel.getChildren().add(4, podkategorie);
		
		    // Domyślnie pokazujemy dania główne
		    pokaz.accept("DANIA_GLOWNE");
		});


        zadanie.setOnFailed(e -> {

            zadanie.getException().printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Nie udało się pobrać menu. Sprawdź, czy serwis menu jest uruchomiony."
            ).showAndWait();
        });

        Thread thread = new Thread(zadanie);
        thread.setDaemon(true);
        thread.start();
    }

    // TWORZENIE KARTY JEDNEGO PRODUKTU
    private VBox stworzKarte(
            String[] produkt, Label koszyk) {

        String nazwa = produkt[1];

        String opis = produkt[2] == null
                ? ""
                : produkt[2];

        BigDecimal cena =
                new BigDecimal(produkt[3]);

        // OZNACZENIE
        Label oznaczenie = new Label(
            "●  DOSTĘPNE"
        );

        oznaczenie.setStyle(
            "-fx-text-fill: #FF5555;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        // NAZWA
        Label nazwaLabel = new Label(nazwa);

        nazwaLabel.setWrapText(true);

        nazwaLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 21px;" +
            "-fx-font-weight: bold;"
        );

        // OPIS
        Label opisLabel = new Label(opis);

        opisLabel.setWrapText(true);

        opisLabel.setStyle(
            "-fx-text-fill: #A1A1AA;" +
            "-fx-font-size: 13px;"
        );

        // CENA
        Label cenaLabel = new Label(
            waluta.format(cena)
        );

        cenaLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        // PRZYCISK DODAWANIA
        Button dodaj = new Button("+ Dodaj");

        String stylPrzycisku =
            "-fx-background-color: #DC2626;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11 17;" +
            "-fx-background-radius: 9;" +
            "-fx-cursor: hand;";

        dodaj.setStyle(stylPrzycisku);

        // EFEKT PO NAJECHANIU MYSZKA
        dodaj.setOnMouseEntered(e ->
            dodaj.setStyle(
                stylPrzycisku.replace(
                    "#DC2626", "#EF4444"
                )
            )
        );

        dodaj.setOnMouseExited(e ->
            dodaj.setStyle(stylPrzycisku)
        );

        // DODAWANIE DO KOSZYKA

		dodaj.setOnAction(e -> {
		
		    int id = Integer.parseInt(produkt[0]);
		
		    koszykProdukty.merge(id, 1, Integer::sum);
		
		    liczbaProduktow++;
		    sumaKoszyka = sumaKoszyka.add(cena);
		
		    koszyk.setText(tekstKoszyka());
		});


        // ODSTEP W KARCIE
        Region wolne = new Region();
        VBox.setVgrow(wolne, Priority.ALWAYS);

        Region odstep = new Region();
        HBox.setHgrow(odstep, Priority.ALWAYS);

        HBox dol = new HBox(
            10, cenaLabel, odstep, dodaj
        );

        dol.setAlignment(Pos.CENTER_LEFT);

        // GOTOWA KARTA
        VBox karta = new VBox(
            15,
            oznaczenie,
            nazwaLabel,
            opisLabel,
            wolne,
            dol
        );

        karta.setPrefWidth(310);
        karta.setPrefHeight(240);

        String stylKarty =
            "-fx-background-color: #1A1D25;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: #343844;" +
            "-fx-border-radius: 15;" +
            "-fx-padding: 24;" +
            "-fx-effect: dropshadow(" +
            "gaussian, rgba(0,0,0,0.25), 14, 0, 0, 4);";

        karta.setStyle(stylKarty);

        // PODSWIETLENIE KARTY
        karta.setOnMouseEntered(e ->
            karta.setStyle(
                stylKarty.replace(
                    "#343844", "#DC2626"
                )
            )
        );

        karta.setOnMouseExited(e ->
            karta.setStyle(stylKarty)
        );

        return karta;
    }

    // PODSUMOWANIE KOSZYKA
    private String tekstKoszyka() {

        return "Koszyk: " + liczbaProduktow
                + "  |  "
                + waluta.format(sumaKoszyka);
    }
    

	private void zlozZamowienie(Label koszyk) {
	
	    if (koszykProdukty.isEmpty()) {
	        new Alert(Alert.AlertType.WARNING,
	                "Koszyk jest pusty!").showAndWait();
	        return;
	    }
	
	    // Blokujemy panel podczas zapisywania
	    customerRoot.setDisable(true);
	
	    Task<Integer> zadanie = new Task<>() {
	
	        @Override
	        protected Integer call() throws Exception {

			return new OrderApiClient().zapiszZamowienie(
			    new HashMap<>(koszykProdukty)
			);

	        }
	    };
	
	    zadanie.setOnSucceeded(e -> {
	
	        int numer = zadanie.getValue();
	
	        koszykProdukty.clear();
	        liczbaProduktow = 0;
	        sumaKoszyka = BigDecimal.ZERO;
	
	        koszyk.setText(tekstKoszyka());
	        customerRoot.setDisable(false);
	
	        new Alert(Alert.AlertType.INFORMATION,
	                "Zamówienie nr " + numer +
	                " zostało złożone!").showAndWait();
	    });
	
	    zadanie.setOnFailed(e -> {
	
	        customerRoot.setDisable(false);
	        zadanie.getException().printStackTrace();
	
	        new Alert(Alert.AlertType.ERROR,
	                "Nie udało się złożyć zamówienia.")
	                .showAndWait();
	    });
	
	    Thread thread = new Thread(zadanie);
	    thread.setDaemon(true);
	    thread.start();
	}
	

@FXML
private void pokazMojeZamowienia() {

    VBox panel = new VBox(18);
    panel.setStyle(
        "-fx-background-color: #0D0F14;" +
        "-fx-padding: 35 45;"
    );

    Button powrot = new Button("← Powrót");
    powrot.setStyle(
        "-fx-background-color: #292D37;" +
        "-fx-text-fill: white;" +
        "-fx-padding: 12 20;"
    );

    powrot.setOnAction(e ->
        customerRoot.setCenter(homePanel)
    );

    Label tytul = new Label("Moje zamówienia");
    tytul.setStyle(
        "-fx-text-fill: white;" +
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;"
    );

    VBox lista = new VBox(12);

    Label ladowanie = new Label("Wczytywanie zamówień...");
    ladowanie.setStyle("-fx-text-fill: white;");
    lista.getChildren().add(ladowanie);

    panel.getChildren().addAll(powrot, tytul, lista);

    ScrollPane scroll = new ScrollPane(panel);
    scroll.setFitToWidth(true);
    scroll.setStyle(
        "-fx-background: #0D0F14;" +
        "-fx-background-color: #0D0F14;"
    );

    customerRoot.setCenter(scroll);

    Task<List<String[]>> zadanie = new Task<>() {
        @Override
        protected List<String[]> call() throws Exception {
		
        	return new OrderApiClient().pobierzMojeZamowienia();

        }
    };

    zadanie.setOnSucceeded(e -> {

        lista.getChildren().clear();

        if (zadanie.getValue().isEmpty()) {
            Label brak = new Label("Nie masz jeszcze zamówień.");
            brak.setStyle("-fx-text-fill: white;");
            lista.getChildren().add(brak);
            return;
        }

        for (String[] zamowienie : zadanie.getValue()) {

            Label karta = new Label(
                "Zamówienie #" + zamowienie[0] +
                "\nData: " + zamowienie[1] +
                "\nStatus: " + zamowienie[2]
            );

            karta.setStyle(
                "-fx-background-color: #1A1D25;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-padding: 22;" +
                "-fx-background-radius: 12;"
            );

            karta.setMaxWidth(Double.MAX_VALUE);
            lista.getChildren().add(karta);
        }
    });

    zadanie.setOnFailed(e -> {
        zadanie.getException().printStackTrace();

        lista.getChildren().clear();

        Label blad = new Label(
            "Nie udało się pobrać zamówień."
        );
        blad.setStyle("-fx-text-fill: #EF4444;");
        lista.getChildren().add(blad);
    });

    Thread thread = new Thread(zadanie);
    thread.setDaemon(true);
    thread.start();
}


@FXML
public void wyloguj() {

    try {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource(
                "/main/resources/gastromanager/view/login_panel.fxml"
            )
        );

        Parent root = loader.load();

        Stage stage = (Stage)
                customerRoot.getScene().getWindow();

        // Usuwamy token po poprawnym zaladowaniu ekranu
        AuthSession.wyloguj();

        stage.setScene(new Scene(root));
        stage.setTitle("GastroManager - Logowanie");
        stage.setMaximized(false);
        stage.setWidth(900);
        stage.setHeight(650);
        stage.show();

    } catch (IOException e) {

        e.printStackTrace();

        new Alert(
            Alert.AlertType.ERROR,
            "Nie udało się wylogować."
        ).showAndWait();
    }
}


}
