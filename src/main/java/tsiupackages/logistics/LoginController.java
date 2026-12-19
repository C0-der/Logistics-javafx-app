package tsiupackages.logistics;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class LoginController {
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label loginStatusLabel;

    @FXML
    public void initialize() {
        usernameField.requestFocus();
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            showAlert("Validation Error", "Please enter your username.", Alert.AlertType.WARNING);
            return;
        }

        char[] password = passwordField.getText().toCharArray();
        if (password.length == 0) {
            showAlert("Validation Error", "Please enter your password.", Alert.AlertType.WARNING);
            return;
        }

        authenticateUser(username, password);
    }

    private void authenticateUser(String username, char[] password) {
        Task<AuthenticatedUser> task = new Task<>() {
            @Override
            protected AuthenticatedUser call() throws SQLException {
                try {
                    return findUser(username, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }
        };

        setAuthenticationInProgress(true);
        loginStatusLabel.setText("Signing in...");
        task.setOnSucceeded(event -> {
            setAuthenticationInProgress(false);
            AuthenticatedUser user = task.getValue();
            if (user == null) {
                passwordField.clear();
                loginStatusLabel.setText("Username or password is incorrect.");
                return;
            }

            loginStatusLabel.setText("");
            navigateToMainMenu(user.role, user.username);
        });
        task.setOnFailed(event -> {
            setAuthenticationInProgress(false);
            passwordField.clear();
            loginStatusLabel.setText("Unable to sign in. Check the database connection.");
            System.err.println("Authentication failed: " + task.getException().getMessage());
        });

        Thread authenticationThread = new Thread(task, "logistics-authentication");
        authenticationThread.setDaemon(true);
        authenticationThread.start();
    }

    private AuthenticatedUser findUser(String username, char[] password) throws SQLException {
        String query = "SELECT user_id, username, password, role FROM users WHERE username = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);

            int userId;
            String storedUsername;
            String storedPassword;
            String role;
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                userId = resultSet.getInt("user_id");
                storedUsername = resultSet.getString("username");
                storedPassword = resultSet.getString("password");
                role = resultSet.getString("role");
            }

            if (!PasswordHasher.verify(password, storedPassword)) {
                return null;
            }

            if (PasswordHasher.needsUpgrade(storedPassword)) {
                String updateQuery = "UPDATE users SET password = ? WHERE user_id = ?";
                try (PreparedStatement update = connection.prepareStatement(updateQuery)) {
                    update.setString(1, PasswordHasher.hash(password));
                    update.setInt(2, userId);
                    update.executeUpdate();
                }
            }

            return new AuthenticatedUser(storedUsername, role);
        }
    }

    private void setAuthenticationInProgress(boolean inProgress) {
        loginButton.setDisable(inProgress);
        cancelButton.setDisable(inProgress);
        usernameField.setDisable(inProgress);
        passwordField.setDisable(inProgress);
    }

    private void navigateToMainMenu(String role, String username) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainMenu.fxml"));
            Parent root = loader.load();

            MainMenuController mainMenuController = loader.getController();
            mainMenuController.setUserRole(role, username);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 780));
            stage.setTitle("LogisticsApp");
            stage.setMinWidth(980);
            stage.setMinHeight(680);
            stage.setResizable(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Could not load the main menu.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        usernameField.clear();
        passwordField.clear();
        loginStatusLabel.setText("");
        usernameField.requestFocus();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private static final class AuthenticatedUser {
        private final String username;
        private final String role;

        private AuthenticatedUser(String username, String role) {
            this.username = username;
            this.role = role;
        }
    }
}
