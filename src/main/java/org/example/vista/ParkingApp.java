package org.example.vista;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;


public class ParkingApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        try {


            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();


            Scene scene = new Scene(root, 600, 400);

            primaryStage.setTitle("Sistema de Parqueadero UNIAJC");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Error al cargar la vista FXML: " + e.getMessage());
            e.printStackTrace();
        }
    }
}