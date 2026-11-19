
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

import main.java.gastromanager.repository.MenuRepository;

public class CustomerController {

    @FXML
    private BorderPane customerRoot;

    @FXML
    private VBox homePanel;

    private int liczbaProduktow = 0;
    private BigDecimal sumaKoszyka = BigDecimal.ZERO;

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

                MenuRepository repository =
                        new MenuRepository();

                return repository.pobierzProdukty()
                    .stream()
                    .filter(p -> "Tak".equals(p[4]))
                    .toList();
            }
        };

        zadanie.setOnSucceeded(e -> {

            produkty.getChildren().clear();

            if (zadanie.getValue().isEmpty()) {

                Label brak = new Label(
                    "Aktualnie brak dostępnych produktów."
                );

                brak.setStyle(
                    "-fx-text-fill: white;"
                );

                produkty.getChildren().add(brak);
                return;
            }

            for (String[] produkt : zadanie.getValue()) {

                produkty.getChildren().add(
                    stworzKarte(produkt, koszyk)
                );
            }
        });

        zadanie.setOnFailed(e -> {

            zadanie.getException().printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Nie udało się pobrać menu z Oracle."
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

            liczbaProduktow++;

            sumaKoszyka =
                sumaKoszyka.add(cena);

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
}
