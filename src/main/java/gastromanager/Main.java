package main.java.gastromanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import java.sql.Connection;
import java.sql.SQLException;
import main.java.gastromanager.database.DatabaseManager;


public class Main extends Application {
	
    private static Stage stage;

    @Override
    public void start(Stage primaryStage) throws IOException {

        stage = primaryStage;


		try (Connection connection = DatabaseManager.getConnection()) {
		
		    System.out.println("Połączenie z Oracle: OK!");
		
		} catch (SQLException e) {
		
		    System.err.println("Błąd połączenia z Oracle!");
		    System.err.println(e.getMessage());
		
		}

        
        stage.setTitle("GastroManager");
        stage.setWidth(900);
        stage.setHeight(650);
        stage.setResizable(false);

        loadScene("/main/resources/gastromanager/view/login_panel.fxml");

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

