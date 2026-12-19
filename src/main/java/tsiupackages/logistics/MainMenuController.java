package tsiupackages.logistics;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainMenuController {

    @FXML
    private Button fleetButton;

    @FXML
    private Button driversButton;

    @FXML
    private Button tripsButton;

    @FXML
    private Button reportsButton;

    @FXML
    private Button signoutButton;

    @FXML
    private Button exitButton;

    @FXML
    private Label welcomeLabel;

    @FXML
    private VBox fleetCard, driversCard, tripsCard, reportsCard;

    private String userRole;
    private String userName;

    public void setUserRole(String role, String name) {
        this.userRole = role;
        this.userName = name;
        configureButtonsByRole();
        if (welcomeLabel != null) {
            String displayRole = role != null ? role.toUpperCase() : "GUEST";
            welcomeLabel.setText("Welcome, " + (name == null ? "User" : name) + "  ·  " + displayRole);
        }
    }

    private void configureButtonsByRole() {
        String role = userRole == null ? "" : userRole.toLowerCase(Locale.ROOT);
        switch (role) {
            case "viewer":
                setModuleAvailable(fleetCard, fleetButton, true);
                setModuleAvailable(driversCard, driversButton, true);
                setModuleAvailable(tripsCard, tripsButton, false);
                setModuleAvailable(reportsCard, reportsButton, true);
                break;
            case "inserter":
                setModuleAvailable(fleetCard, fleetButton, false);
                setModuleAvailable(driversCard, driversButton, false);
                setModuleAvailable(tripsCard, tripsButton, true);
                setModuleAvailable(reportsCard, reportsButton, false);
                break;
            case "admin":
                setModuleAvailable(fleetCard, fleetButton, true);
                setModuleAvailable(driversCard, driversButton, true);
                setModuleAvailable(tripsCard, tripsButton, true);
                setModuleAvailable(reportsCard, reportsButton, true);
                break;
            default:
                setModuleAvailable(fleetCard, fleetButton, false);
                setModuleAvailable(driversCard, driversButton, false);
                setModuleAvailable(tripsCard, tripsButton, false);
                setModuleAvailable(reportsCard, reportsButton, false);
                break;
        }
    }

    private void setModuleAvailable(VBox card, Button button, boolean available) {
        card.setVisible(available);
        card.setManaged(available);
        button.setDisable(!available);
    }

    @FXML
    private void handleFleet(ActionEvent event) {
        navigateTo("Fleet-Management.fxml", "Fleet Management");
    }

    @FXML
    private void handleDrivers(ActionEvent event) {
        navigateTo("Driver-Management.fxml", "Driver Management");
    }

    @FXML
    private void handleTrips(ActionEvent event) {
        navigateTo("Trip-Management.fxml", "Trip Management");
    }

    @FXML
    private void handleReports(ActionEvent event) {
        navigateTo("Reports-Screen.fxml", "Reports");
    }

    @FXML
    private void handleSignout(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Sign Out");
        confirmAlert.setHeaderText("Confirm Sign Out");
        confirmAlert.setContentText("Are you sure you want to sign out?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Stage stage = (Stage) signoutButton.getScene().getWindow();
                Parent root = FXMLLoader.load(getClass().getResource("Login Screen.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("LogisticsApp - Sign in");
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Error", "Could not load Login screen: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleExit(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Exit Application");
        confirmAlert.setHeaderText("Confirm Exit");
        confirmAlert.setContentText("Are you sure you want to exit the application?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
        }
    }

    private void navigateTo(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            // Pass user role and name to the next controller based on which screen is loading
            switch (fxmlFile) {
                case "Driver-Management.fxml":
                    DriverController driverController = loader.getController();
                    driverController.setUserRole(userRole, userName);
                    break;

                case "Fleet-Management.fxml":
                    FleetController fleetController = loader.getController();
                    fleetController.setUserRole(userRole, userName);
                    break;

                case "Trip-Management.fxml":
                    TripController tripController = loader.getController();
                    tripController.setUserRole(userRole, userName);
                    break;

                case "Reports-Screen.fxml":
                    ReportsController reportsController = loader.getController();
                    reportsController.setUserRole(userRole, userName);
                    break;

                default:
                    // Handle any other FXML files if needed
                    break;
            }

            Stage stage = (Stage) signoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 780));
            stage.setTitle("LogisticsApp - " + title);
            stage.setMinWidth(980);
            stage.setMinHeight(680);
            stage.setResizable(true);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Could not load " + fxmlFile + ": " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An unexpected error occurred: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Getter methods for testing or external access
    public String getUserRole() {
        return userRole;
    }

    public String getUserName() {
        return userName;
    }
}