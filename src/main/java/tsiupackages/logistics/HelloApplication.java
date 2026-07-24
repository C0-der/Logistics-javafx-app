package tsiupackages.logistics;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        try {
            // Make sure the FXML filename matches exactly
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Login Screen.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 533);
            stage.setTitle("TT Logistics Company Co");
            stage.setScene(scene);
            stage.setResizable(false); // Optional: prevents window resizing
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading Login.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}