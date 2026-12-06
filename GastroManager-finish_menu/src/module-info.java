module projekt_lokal_gastro {

    // JAVAFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // BAZA DANYCH
    requires java.sql;

    // KOMUNIKACJA Z MIKROSERWISAMI
    requires java.net.http;

    // OBSLUGA JSON
    requires com.google.gson;

    // GLOWNA KLASA APLIKACJI
    exports main.java.gastromanager;

    // KONTROLERY JAVAFX
    opens main.java.gastromanager.controller to javafx.fxml;

}
