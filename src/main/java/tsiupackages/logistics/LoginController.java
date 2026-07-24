package tsiupackages.logistics;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import javax.sound.sampled.Line;
import java.sql.*;
import java.util.Optional;

public class LoginController {

    @FXML
    private ImageView img;

    @FXML
    private Label lblTitle, lblTagline, lblLoginTitle, lblUsername, lblPassword;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton, cancelButton;

    @FXML
    private Pane loginPane;

    @FXML
    private Line line;

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/ttlogisticsdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "N12v11a2j1";

    private String currentUserRole = null;
    private String currentUsername = null;

    @FXML
    public void initialize() {
        // Add any initialization code here
        usernameField.setPromptText("Enter username");
        passwordField.setPromptText("Enter password");
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // Validate input fields
        if (username.isEmpty()) {
            showAlert("Validation Error", "Please enter username.", Alert.AlertType.WARNING);
            return;
        }

        if (password.isEmpty()) {
            showAlert("Validation Error", "Please enter password.", Alert.AlertType.WARNING);
            return;
        }

        // Authenticate user
        authenticateUser(username, password);
    }

    private void authenticateUser(String username, String password) {
        String query = "SELECT user_id, username, password, role FROM users WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("password");

                // Check password (assuming plain text for simplicity - in production, use hashing)
                if (password.equals(storedPassword)) {
                    currentUserRole = rs.getString("role");
                    currentUsername = rs.getString("username");

                    showAlert("Login Success", "Welcome " + currentUsername + "!", Alert.AlertType.INFORMATION);

                    // Navigate to Main Menu with role-based access
                    navigateToMainMenu();

                } else {
                    showAlert("Login Failed", "Invalid password. Please try again.", Alert.AlertType.ERROR);
                    passwordField.clear();
                }
            } else {
                showAlert("Login Failed", "Username not found or account is inactive.", Alert.AlertType.ERROR);
                usernameField.clear();
                passwordField.clear();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not connect to database: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void navigateToMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainMenu.fxml"));
            Parent root = loader.load();

            // Get the controller and pass the user role
            MainMenuController mainMenuController = loader.getController();
            mainMenuController.setUserRole(currentUserRole, currentUsername);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Main Menu - TT Logistics");
            stage.setMaximized(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Could not load Main Menu: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Cancel Login");
        confirmAlert.setHeaderText("Confirm Cancellation");
        confirmAlert.setContentText("Are you sure you want to cancel login?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            usernameField.clear();
            passwordField.clear();
            usernameField.requestFocus();
            showAlert("Cancelled", "Login cancelled. Please try again.", Alert.AlertType.INFORMATION);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}