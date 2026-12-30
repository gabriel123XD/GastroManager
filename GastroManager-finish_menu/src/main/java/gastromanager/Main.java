package main.java.gastromanager;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage stage;

    @Override
    public void start(Stage primaryStage) throws IOException {

        stage = primaryStage;

        stage.setTitle("GastroManager");
        stage.setWidth(900);
        stage.setHeight(650);
        stage.setResizable(false);

        loadScene(
            "/main/resources/gastromanager/view/login_panel.fxml"
        );

        stage.show();
    }

    public static void loadScene(String sciezka) {

        try {
            FXMLLoader loader = new FXMLLoader(
                Main.class.getResource(sciezka)
            );

            Parent root = loader.load();

            Scene scene = new Scene(root);
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
