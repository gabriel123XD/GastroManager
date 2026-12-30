package main.java.gastromanager.controller;

import java.util.List;
import java.util.stream.Collectors;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import main.java.gastromanager.Main;
import main.java.gastromanager.client.ChefApiClient;
import main.java.gastromanager.session.AuthSession;

public class ChefController {

    @FXML private VBox newList;
    @FXML private VBox acceptedList;
    @FXML private VBox preparingList;
    @FXML private VBox readyList;

    @FXML private Label statusLabel;
    @FXML private Button refreshButton;

    private final ChefApiClient api = new ChefApiClient();

    @FXML
    private void initialize() {
        odswiez();
    }

    @FXML
    public void odswiez() {

        refreshButton.setDisable(true);

        Task<List<ChefApiClient.Zamowienie>> zadanie =
                new Task<>() {

            @Override
            protected List<ChefApiClient.Zamowienie> call()
                    throws Exception {

                return api.pobierzZamowienia();
            }
        };

        zadanie.setOnSucceeded(e -> {

            pokazZamowienia(zadanie.getValue());

            refreshButton.setDisable(false);

        });

        zadanie.setOnFailed(e -> {

            refreshButton.setDisable(false);
            statusLabel.setText("Błąd pobierania zamówień.");

            zadanie.getException().printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Nie udało się pobrać zamówień:\n"
                    + zadanie.getException().getMessage()
            ).showAndWait();
        });

        Thread watek = new Thread(zadanie);
        watek.setDaemon(true);
        watek.start();
    }

    private void pokazZamowienia(
            List<ChefApiClient.Zamowienie> zamowienia) {

        newList.getChildren().clear();
        acceptedList.getChildren().clear();
        preparingList.getChildren().clear();
        readyList.getChildren().clear();

        for (ChefApiClient.Zamowienie zamowienie :
                zamowienia) {

            VBox kontener = switch (zamowienie.status()) {
                case "NEW" -> newList;
                case "PENDING" -> acceptedList;
                case "PREPARING" -> preparingList;
                case "READY" -> readyList;
                default -> null;
            };

            if (kontener != null) {
                kontener.getChildren().add(
                    stworzKarte(zamowienie)
                );
            }
        }

        pokazBrak(newList, "Brak nowych zamówień.");
        pokazBrak(acceptedList, "Brak przyjętych zamówień.");
        pokazBrak(
            preparingList,
            "Brak zamówień w przygotowaniu."
        );
        pokazBrak(readyList, "Brak gotowych zamówień.");
    }

    private void pokazBrak(VBox kontener, String tekst) {

        if (!kontener.getChildren().isEmpty()) {
            return;
        }

        Label brak = new Label(tekst);

        brak.setStyle(
            "-fx-text-fill: #64748B;" +
            "-fx-font-size: 15px;" +
            "-fx-padding: 20;"
        );

        kontener.getChildren().add(brak);
    }

    private VBox stworzKarte(
            ChefApiClient.Zamowienie zamowienie) {

        Label tytul = new Label(
            "Zamówienie #" + zamowienie.id()
        );

        tytul.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1E293B;"
        );

        Label data = new Label(
            "Data: " + zamowienie.data()
        );

        data.setStyle("-fx-text-fill: #64748B;");

        Label status = new Label(
            "Status: " + nazwaStatusu(zamowienie.status())
        );

        status.setStyle(
            "-fx-text-fill: #2563EB;" +
            "-fx-font-weight: bold;"
        );

        String pozycje;

        if (zamowienie.pozycje().isEmpty()) {

            pozycje = "Brak pozycji zamówienia.";

        } else {

            pozycje = zamowienie.pozycje()
                .stream()
                .map(p -> p.ilosc() + " × " + p.nazwa())
                .collect(Collectors.joining("\n"));
        }

        Label produkty = new Label(pozycje);

        produkty.setWrapText(true);
        produkty.setMaxWidth(Double.MAX_VALUE);

        produkty.setStyle(
            "-fx-text-fill: #334155;" +
            "-fx-font-size: 15px;" +
            "-fx-padding: 12;" +
            "-fx-background-color: #F1F5F9;" +
            "-fx-background-radius: 8;"
        );

        VBox karta = new VBox(
            12, tytul, data, status, produkty
        );

        karta.setMaxWidth(Double.MAX_VALUE);

        karta.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 12;" +
            "-fx-padding: 20;"
        );

        String akcja = switch (zamowienie.status()) {
            case "NEW" -> "ACCEPT";
            case "PENDING" -> "START";
            case "PREPARING" -> "READY";
            default -> null;
        };

        if (akcja != null) {

            String napis = switch (akcja) {
                case "ACCEPT" -> "Przyjmij zamówienie";
                case "START" -> "Rozpocznij przygotowanie";
                case "READY" -> "Oznacz jako gotowe";
                default -> "";
            };

            Button przycisk = new Button(napis);

            przycisk.setStyle(
                "-fx-background-color: #16A34A;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            );

            przycisk.setOnAction(e ->
                wykonajAkcje(
                    zamowienie.id(),
                    akcja,
                    przycisk
                )
            );

            HBox dol = new HBox(
                10, new Region(), przycisk
            );

            dol.setAlignment(Pos.CENTER_RIGHT);

            HBox.setHgrow(
                dol.getChildren().get(0),
                Priority.ALWAYS
            );

            karta.getChildren().add(dol);
        }

        return karta;
    }

    private String nazwaStatusu(String status) {

        return switch (status) {
            case "NEW" -> "Nowe";
            case "PENDING" -> "Przyjęte";
            case "PREPARING" -> "W przygotowaniu";
            case "READY" -> "Gotowe";
            default -> status;
        };
    }

    private void wykonajAkcje(
            int id,
            String akcja,
            Button przycisk) {

        przycisk.setDisable(true);

        Task<Void> zadanie = new Task<>() {

            @Override
            protected Void call() throws Exception {

                api.wykonajAkcje(id, akcja);
                return null;
            }
        };

        zadanie.setOnSucceeded(e -> {

            // Po zmianie pobieramy aktualne statusy.
            odswiez();
        });

        zadanie.setOnFailed(e -> {

            przycisk.setDisable(false);

            zadanie.getException().printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Nie udało się zmienić statusu:\n"
                    + zadanie.getException().getMessage()
            ).showAndWait();

            odswiez();
        });

        Thread watek = new Thread(zadanie);
        watek.setDaemon(true);
        watek.start();
    }

    @FXML
    public void wyloguj() {

        AuthSession.wyloguj();

        Main.loadScene(
            "/main/resources/gastromanager/view/login_panel.fxml"
        );
    }
}
