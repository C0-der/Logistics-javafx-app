package tsiupackages.logistics;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

public class FleetController {

    @FXML
    private ImageView img;

    @FXML
    private Label lbl1, lb2, lbl3, lbl4, lbl5, lbl6, lbl7, lbl8, lbl9;

    @FXML
    private Pane pane1, pane2;

    @FXML
    private Button mainMenuButton, signOutButton, mainButton, vehicleButton;

    // Vehicles Table
    @FXML
    private TableView<Vehicle> vehiclesTable;
    @FXML
    private TableColumn<Vehicle, Integer> vehicleIdCol;
    @FXML
    private TableColumn<Vehicle, String> registrationCol;
    @FXML
    private TableColumn<Vehicle, String> typeCol;
    @FXML
    private TableColumn<Vehicle, Integer> capacityCol;
    @FXML
    private TableColumn<Vehicle, LocalDate> purchaseDateCol;
    @FXML
    private TableColumn<Vehicle, Integer> depotIdCol;

    // Maintenance Table
    @FXML
    private TableView<MaintenanceRecord> maintenanceTable;
    @FXML
    private TableColumn<MaintenanceRecord, Integer> maintenanceIdCol;
    @FXML
    private TableColumn<MaintenanceRecord, Integer> maintenanceVehicleIdCol;
    @FXML
    private TableColumn<MaintenanceRecord, String> maintenanceTypeCol;
    @FXML
    private TableColumn<MaintenanceRecord, LocalDate> maintenanceDateCol;
    @FXML
    private TableColumn<MaintenanceRecord, Double> maintenanceCostCol;

    private String userRole;
    private String userName;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ttlogisticsdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "N12v11a2j1";

    private ObservableList<Vehicle> vehiclesData = FXCollections.observableArrayList();
    private ObservableList<MaintenanceRecord> maintenanceData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupVehicleTableColumns();
        setupMaintenanceTableColumns();
        setupLabelHandlers();
        viewVehiclesFromDatabase();
        viewMaintenancesFromDatabase();
        applyRoleBasedAccess();
    }

    private void setupVehicleTableColumns() {
        if (vehicleIdCol != null) vehicleIdCol.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        if (registrationCol != null) registrationCol.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        if (typeCol != null) typeCol.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        if (capacityCol != null) capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        if (purchaseDateCol != null) purchaseDateCol.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));
        if (depotIdCol != null) depotIdCol.setCellValueFactory(new PropertyValueFactory<>("depotId"));
    }

    private void setupMaintenanceTableColumns() {
        if (maintenanceIdCol != null) maintenanceIdCol.setCellValueFactory(new PropertyValueFactory<>("maintenanceId"));
        if (maintenanceVehicleIdCol != null) maintenanceVehicleIdCol.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        if (maintenanceTypeCol != null) maintenanceTypeCol.setCellValueFactory(new PropertyValueFactory<>("maintenanceType"));
        if (maintenanceDateCol != null) maintenanceDateCol.setCellValueFactory(new PropertyValueFactory<>("maintenanceDate"));
        if (maintenanceCostCol != null) maintenanceCostCol.setCellValueFactory(new PropertyValueFactory<>("cost"));
    }

    public void setUserRole(String role, String name) {
        this.userRole = role;
        this.userName = name;
        applyRoleBasedAccess();
    }

    private void applyRoleBasedAccess() {
        if (userRole == null) return;

        switch (userRole.toLowerCase()) {
            case "viewer":
                if (lbl3 != null) { lbl3.setDisable(true); lbl3.setStyle("-fx-opacity: 0.5;"); }
                if (lbl4 != null) { lbl4.setDisable(true); lbl4.setStyle("-fx-opacity: 0.5;"); }
                if (lbl7 != null) { lbl7.setDisable(true); lbl7.setStyle("-fx-opacity: 0.5;"); }
                if (lbl9 != null) { lbl9.setDisable(true); lbl9.setStyle("-fx-opacity: 0.5;"); }
                if (mainButton != null) { mainButton.setDisable(true); mainButton.setStyle("-fx-opacity: 0.5;"); }
                break;
            case "inserter":
                if (lbl4 != null) { lbl4.setDisable(true); lbl4.setStyle("-fx-opacity: 0.5;"); }
                if (lbl9 != null) { lbl9.setDisable(true); lbl9.setStyle("-fx-opacity: 0.5;"); }
                break;
            case "admin":
                break;
        }
    }

    private void setupLabelHandlers() {
        if (lbl3 != null) lbl3.setOnMouseClicked(event -> addNewVehicle());
        if (lbl4 != null) lbl4.setOnMouseClicked(event -> deleteVehicle());
        if (lbl5 != null) lbl5.setOnMouseClicked(event -> viewVehiclesFromDatabase());
        if (lbl7 != null) lbl7.setOnMouseClicked(event -> scheduleMaintenance());
        if (lbl8 != null) lbl8.setOnMouseClicked(event -> viewMaintenancesFromDatabase());
        if (lbl9 != null) lbl9.setOnMouseClicked(event -> retireVehicle());
    }

    @FXML
    private void handleMainMenuButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainMenu.fxml"));
            Parent root = loader.load();
            MainMenuController mainMenuController = loader.getController();
            mainMenuController.setUserRole(userRole, userName);
            Stage stage = (Stage) mainMenuButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Main Menu");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not load Main Menu: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSignoutButton(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Sign Out");
        confirmAlert.setHeaderText("Confirm Sign Out");
        confirmAlert.setContentText("Are you sure you want to sign out?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) signOutButton.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Login");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Could not load Login Screen: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleMaintenancesButton(ActionEvent event) {
        if ("viewer".equals(userRole)) {
            showAlert("Access Denied", "Viewers cannot schedule maintenance.", Alert.AlertType.WARNING);
            return;
        }
        scheduleMaintenance();
    }

    @FXML
    private void handleViewVehiclesButton(ActionEvent event) {
        viewVehiclesFromDatabase();
    }

    private void addNewVehicle() {
        if ("viewer".equals(userRole)) {
            showAlert("Access Denied", "Viewers cannot add vehicles.", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Vehicle> dialog = new Dialog<>();
        dialog.setTitle("Add New Vehicle");
        dialog.setHeaderText("Enter Vehicle Information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField registrationNumberField = new TextField();
        registrationNumberField.setPromptText("e.g., ABC-1234");

        TextField vehicleTypeField = new TextField();
        vehicleTypeField.setPromptText("e.g., Truck, Van, Car");

        TextField capacityField = new TextField();
        capacityField.setPromptText("e.g., 5000 (kg)");

        DatePicker purchaseDatePicker = new DatePicker();
        purchaseDatePicker.setValue(LocalDate.now());

        TextField depotIdField = new TextField();
        depotIdField.setPromptText("e.g., 1");

        grid.add(new Label("Registration Number:"), 0, 0);
        grid.add(registrationNumberField, 1, 0);
        grid.add(new Label("Vehicle Type:"), 0, 1);
        grid.add(vehicleTypeField, 1, 1);
        grid.add(new Label("Capacity (kg):"), 0, 2);
        grid.add(capacityField, 1, 2);
        grid.add(new Label("Purchase Date:"), 0, 3);
        grid.add(purchaseDatePicker, 1, 3);
        grid.add(new Label("Depot ID:"), 0, 4);
        grid.add(depotIdField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    return new Vehicle(
                            0,
                            registrationNumberField.getText().trim(),
                            vehicleTypeField.getText().trim(),
                            Integer.parseInt(capacityField.getText().trim()),
                            purchaseDatePicker.getValue(),
                            Integer.parseInt(depotIdField.getText().trim())
                    );
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Capacity and Depot ID must be valid numbers.", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<Vehicle> result = dialog.showAndWait();
        result.ifPresent(vehicle -> {
            if (validateVehicle(vehicle)) {
                addVehicleToDatabase(vehicle);
            }
        });
    }

    private boolean validateVehicle(Vehicle vehicle) {
        if (vehicle.getRegistrationNumber() == null || vehicle.getRegistrationNumber().trim().isEmpty()) {
            showAlert("Validation Error", "Registration number is required.", Alert.AlertType.WARNING);
            return false;
        }
        if (vehicle.getVehicleType() == null || vehicle.getVehicleType().trim().isEmpty()) {
            showAlert("Validation Error", "Vehicle type is required.", Alert.AlertType.WARNING);
            return false;
        }
        if (vehicle.getCapacity() <= 0) {
            showAlert("Validation Error", "Capacity must be greater than 0.", Alert.AlertType.WARNING);
            return false;
        }
        if (vehicle.getPurchaseDate() == null) {
            showAlert("Validation Error", "Purchase date is required.", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void addVehicleToDatabase(Vehicle vehicle) {
        String query = "INSERT INTO Vehicle (registration_number, vehicle_type, capacity, purchase_date, depot_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, vehicle.getRegistrationNumber());
            pstmt.setString(2, vehicle.getVehicleType());
            pstmt.setInt(3, vehicle.getCapacity());
            pstmt.setDate(4, Date.valueOf(vehicle.getPurchaseDate()));
            pstmt.setInt(5, vehicle.getDepotId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int vehicleId = generatedKeys.getInt(1);
                    showAlert("Success", "Vehicle added successfully! Vehicle ID: " + vehicleId, Alert.AlertType.INFORMATION);
                }
                viewVehiclesFromDatabase();
            } else {
                showAlert("Error", "Failed to add vehicle.", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate")) {
                showAlert("Database Error", "Registration number already exists.", Alert.AlertType.ERROR);
            } else if (e.getMessage().contains("foreign key")) {
                showAlert("Database Error", "Invalid Depot ID. Please check the depot exists.", Alert.AlertType.ERROR);
            } else {
                showAlert("Database Error", "Could not add vehicle: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void deleteVehicle() {
        if (!"admin".equals(userRole)) {
            showAlert("Access Denied", "Only administrators can delete vehicles.", Alert.AlertType.WARNING);
            return;
        }

        if (vehiclesTable == null) {
            showAlert("Error", "Vehicle table not available.", Alert.AlertType.ERROR);
            return;
        }

        Vehicle selectedVehicle = vehiclesTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) {
            showAlert("No Selection", "Please select a vehicle from the table first.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText("Delete Vehicle");
        confirmAlert.setContentText("Are you sure you want to delete vehicle " + selectedVehicle.getRegistrationNumber() + "?");

        Optional<ButtonType> confirmResult = confirmAlert.showAndWait();
        if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
            deleteVehicleFromDatabase(selectedVehicle.getVehicleId());
        }
    }

    private void deleteVehicleFromDatabase(int vehicleId) {
        String query = "DELETE FROM Vehicle WHERE vehicle_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, vehicleId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                showAlert("Success", "Vehicle has been deleted.", Alert.AlertType.INFORMATION);
                viewVehiclesFromDatabase();
            } else {
                showAlert("Not Found", "No vehicle found with ID: " + vehicleId, Alert.AlertType.WARNING);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not delete vehicle: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void viewVehiclesFromDatabase() {
        if (vehiclesData == null) {
            vehiclesData = FXCollections.observableArrayList();
        }
        vehiclesData.clear();

        String query = "SELECT v.vehicle_id, v.registration_number, v.vehicle_type, v.capacity, v.purchase_date, v.depot_id " +
                "FROM Vehicle v ORDER BY v.vehicle_id";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("vehicle_type"),
                        rs.getInt("capacity"),
                        rs.getDate("purchase_date") != null ? rs.getDate("purchase_date").toLocalDate() : null,
                        rs.getInt("depot_id")
                );
                vehiclesData.add(vehicle);
            }

            if (vehiclesTable != null) {
                vehiclesTable.setItems(vehiclesData);
            }

            if (vehiclesData.isEmpty()) {
                showAlert("Information", "No vehicles found in the database.", Alert.AlertType.INFORMATION);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not fetch vehicles: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void viewMaintenancesFromDatabase() {
        if (maintenanceData == null) {
            maintenanceData = FXCollections.observableArrayList();
        }
        maintenanceData.clear();

        String query = "SELECT * FROM Maintenance ORDER BY maintenance_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                MaintenanceRecord record = new MaintenanceRecord(
                        rs.getInt("maintenance_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("maintenance_type"),
                        rs.getDate("maintenance_date").toLocalDate(),
                        rs.getDouble("cost")
                );
                maintenanceData.add(record);
            }

            if (maintenanceTable != null) {
                maintenanceTable.setItems(maintenanceData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not fetch maintenance records: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void scheduleMaintenance() {
        if ("viewer".equals(userRole)) {
            showAlert("Access Denied", "Viewers cannot schedule maintenance.", Alert.AlertType.WARNING);
            return;
        }

        if (vehiclesTable == null) {
            showAlert("Error", "Vehicle table not available.", Alert.AlertType.ERROR);
            return;
        }

        Vehicle selectedVehicle = vehiclesTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) {
            showAlert("No Selection", "Please select a vehicle from the table first.", Alert.AlertType.WARNING);
            return;
        }

        Dialog<MaintenanceData> dialog = new Dialog<>();
        dialog.setTitle("Schedule Maintenance");
        dialog.setHeaderText("Schedule Maintenance for Vehicle: " + selectedVehicle.getRegistrationNumber());

        ButtonType scheduleButton = new ButtonType("Schedule", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(scheduleButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> maintenanceTypeCombo = new ComboBox<>();
        maintenanceTypeCombo.getItems().addAll("Oil Change", "Tire Rotation", "Brake Service", "Engine Tune-up", "Transmission Service", "Battery Replacement", "Other");
        maintenanceTypeCombo.setValue("Oil Change");

        DatePicker maintenanceDatePicker = new DatePicker();
        maintenanceDatePicker.setValue(LocalDate.now());

        TextField costField = new TextField();
        costField.setPromptText("e.g., 150.00");

        grid.add(new Label("Maintenance Type:"), 0, 0);
        grid.add(maintenanceTypeCombo, 1, 0);
        grid.add(new Label("Maintenance Date:"), 0, 1);
        grid.add(maintenanceDatePicker, 1, 1);
        grid.add(new Label("Cost:"), 0, 2);
        grid.add(costField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == scheduleButton) {
                try {
                    double cost = Double.parseDouble(costField.getText());
                    if (cost <= 0) {
                        showAlert("Invalid Input", "Cost must be greater than 0.", Alert.AlertType.ERROR);
                        return null;
                    }
                    return new MaintenanceData(
                            maintenanceTypeCombo.getValue(),
                            maintenanceDatePicker.getValue(),
                            cost,
                            selectedVehicle.getVehicleId()
                    );
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter a valid cost amount.", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<MaintenanceData> result = dialog.showAndWait();
        result.ifPresent(maintenanceData -> {
            callRecordMaintenanceProcedure(maintenanceData);
        });
    }

    private void callRecordMaintenanceProcedure(MaintenanceData maintenance) {
        String call = "{CALL record_vehicle_maintenance(?, ?, ?, ?)}";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             CallableStatement cstmt = conn.prepareCall(call)) {

            cstmt.setInt(1, maintenance.vehicleId);
            cstmt.setDate(2, Date.valueOf(maintenance.maintenanceDate));
            cstmt.setString(3, maintenance.maintenanceType);
            cstmt.setDouble(4, maintenance.cost);

            cstmt.execute();
            showAlert("Success", "Maintenance scheduled successfully for Vehicle ID: " + maintenance.vehicleId, Alert.AlertType.INFORMATION);
            viewMaintenancesFromDatabase();
            viewVehiclesFromDatabase();

        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage().contains("negative")) {
                showAlert("Error", "Maintenance cost cannot be negative.", Alert.AlertType.ERROR);
            } else {
                showAlert("Database Error", "Could not schedule maintenance: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void retireVehicle() {
        if (!"admin".equals(userRole)) {
            showAlert("Access Denied", "Only administrators can retire vehicles.", Alert.AlertType.WARNING);
            return;
        }

        if (vehiclesTable == null) {
            showAlert("Error", "Vehicle table not available.", Alert.AlertType.ERROR);
            return;
        }

        Vehicle selectedVehicle = vehiclesTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) {
            showAlert("No Selection", "Please select a vehicle from the table first.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Retirement");
        confirmAlert.setHeaderText("Retire Vehicle");
        confirmAlert.setContentText("Are you sure you want to retire vehicle " + selectedVehicle.getRegistrationNumber() + "?");

        Optional<ButtonType> confirmResult = confirmAlert.showAndWait();
        if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
            retireVehicleInDatabase(selectedVehicle.getVehicleId());
        }
    }

    private void retireVehicleInDatabase(int vehicleId) {
        String query = "DELETE FROM Vehicle WHERE vehicle_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, vehicleId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                showAlert("Success", "Vehicle has been retired and removed from fleet.", Alert.AlertType.INFORMATION);
                viewVehiclesFromDatabase();
            } else {
                showAlert("Not Found", "No vehicle found with ID: " + vehicleId, Alert.AlertType.WARNING);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not retire vehicle: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    // Vehicle Model Class
    public static class Vehicle {
        private final int vehicleId;
        private final String registrationNumber;
        private final String vehicleType;
        private final int capacity;
        private final LocalDate purchaseDate;
        private final int depotId;

        public Vehicle(int vehicleId, String registrationNumber, String vehicleType, int capacity, LocalDate purchaseDate, int depotId) {
            this.vehicleId = vehicleId;
            this.registrationNumber = registrationNumber;
            this.vehicleType = vehicleType;
            this.capacity = capacity;
            this.purchaseDate = purchaseDate;
            this.depotId = depotId;
        }

        public int getVehicleId() { return vehicleId; }
        public String getRegistrationNumber() { return registrationNumber; }
        public String getVehicleType() { return vehicleType; }
        public int getCapacity() { return capacity; }
        public LocalDate getPurchaseDate() { return purchaseDate; }
        public int getDepotId() { return depotId; }
    }

    // Maintenance Record Model Class
    public static class MaintenanceRecord {
        private final int maintenanceId;
        private final int vehicleId;
        private final String maintenanceType;
        private final LocalDate maintenanceDate;
        private final double cost;

        public MaintenanceRecord(int maintenanceId, int vehicleId, String maintenanceType, LocalDate maintenanceDate, double cost) {
            this.maintenanceId = maintenanceId;
            this.vehicleId = vehicleId;
            this.maintenanceType = maintenanceType;
            this.maintenanceDate = maintenanceDate;
            this.cost = cost;
        }

        public int getMaintenanceId() { return maintenanceId; }
        public int getVehicleId() { return vehicleId; }
        public String getMaintenanceType() { return maintenanceType; }
        public LocalDate getMaintenanceDate() { return maintenanceDate; }
        public double getCost() { return cost; }
    }

    // Maintenance Data inner class for dialog
    private static class MaintenanceData {
        String maintenanceType;
        LocalDate maintenanceDate;
        double cost;
        int vehicleId;

        MaintenanceData(String maintenanceType, LocalDate maintenanceDate, double cost, int vehicleId) {
            this.maintenanceType = maintenanceType;
            this.maintenanceDate = maintenanceDate;
            this.cost = cost;
            this.vehicleId = vehicleId;
        }
    }
}