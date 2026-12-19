package tsiupackages.logistics;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class LogisticsApp extends Application {
    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(LogisticsApp.class.getResource("Login Screen.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("LogisticsApp");
            stage.setScene(scene);
            stage.setMinWidth(780);
            stage.setMinHeight(600);
            stage.setResizable(true);
            ResponsiveLayout.install(stage);
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading Login Screen.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}