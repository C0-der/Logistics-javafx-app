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
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

public class ReportsController {

    @FXML
    private ImageView img1;

    @FXML
    private Label lbl1, lbl2, lbl3, lbl4, lbl5, lbl6, lbl7, lbl8, lbl9, lbl10;

    @FXML
    private ListView<String> lv1, lv2, lv3, lv4, lv5;

    @FXML
    private TableView<Report> reportTable;

    @FXML
    private TableColumn<Report, String> tableNameCol;

    @FXML
    private TableColumn<Report, LocalDate> tableDateCol;

    @FXML
    private TableColumn<Report, String> tableDescriptionCol;

    @FXML
    private TextField nameField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Button mainMenuButton, signoutButton, sendButton, cancelButton, deleteButton, updateButton, refreshButton;

    @FXML
    private Button viewActiveDeliveriesBtn, viewDriverWorkloadBtn, viewDeliveryLogsBtn;
    @FXML
    private Button viewCompletedDeliveriesBtn, viewPendingDeliveriesBtn, viewVehicleMaintenanceBtn;
    @FXML
    private Button viewDriverAssignmentBtn, viewDepotReportBtn;

    // New buttons for functions
    @FXML
    private Button viewDeliveriesByDriverBtn, viewMaintenanceCostByVehicleBtn;

    private final ObservableList<Report> reportList = FXCollections.observableArrayList();
    private Report selectedReport = null;
    private Integer selectedReportId = null;
    private String userRole;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ttlogisticsdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "N12v11a2j1";

    @FXML
    public void initialize() {
        // Initialize table columns
        if (tableNameCol != null) tableNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        if (tableDateCol != null) tableDateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        if (tableDescriptionCol != null) tableDescriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Load all statistics
        loadStatistics();

        // Load reports into table
        loadReportsFromDatabase();

        // Set up date picker with current date
        if (datePicker != null) datePicker.setValue(LocalDate.now());

        // Add selection listener to table
        setupTableSelectionListener();

        // Setup field listeners
        setupFieldListeners();

        // Initially disable update and delete buttons
        if (updateButton != null) updateButton.setDisable(true);
        if (deleteButton != null) deleteButton.setDisable(true);

        // Load additional stats for lv5
        loadTotalMaintenances();
    }

    // ==================== NEW FUNCTIONS ====================

    @FXML
    private void handleViewDeliveriesByDriver(ActionEvent event) {
        // Get driver ID from user
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Driver Deliveries Report");
        dialog.setHeaderText("Enter Driver ID");
        dialog.setContentText("Please enter the Driver ID (person_id):");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            try {
                int driverId = Integer.parseInt(result.get().trim());
                callTotalDeliveriesByDriverFunction(driverId);
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid Driver ID number.", Alert.AlertType.ERROR);
            }
        }
    }

    private void callTotalDeliveriesByDriverFunction(int driverId) {
        String query = "{? = CALL total_deliveries_by_driver(?)}";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             CallableStatement cstmt = conn.prepareCall(query)) {

            cstmt.registerOutParameter(1, Types.INTEGER);
            cstmt.setInt(2, driverId);
            cstmt.execute();

            int deliveryCount = cstmt.getInt(1);

            // Get driver name
            String driverName = getDriverName(driverId);

            String content = "═══════════════════════════════════════════════════════════════════\n";
            content += "              TOTAL DELIVERIES BY DRIVER REPORT                          \n";
            content += "═══════════════════════════════════════════════════════════════════\n\n";
            content += "Driver ID: " + driverId + "\n";
            content += "Driver Name: " + driverName + "\n";
            content += "Total Deliveries: " + deliveryCount + "\n";
            content += "═══════════════════════════════════════════════════════════════════\n";

            showReportDialog("Driver Deliveries Report", content);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not get deliveries count: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private String getDriverName(int driverId) {
        String query = "SELECT full_name FROM Person WHERE person_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, driverId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("full_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown Driver";
    }

    @FXML
    private void handleViewMaintenanceCostByVehicle(ActionEvent event) {
        // Get vehicle ID from user
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Vehicle Maintenance Cost Report");
        dialog.setHeaderText("Enter Vehicle ID");
        dialog.setContentText("Please enter the Vehicle ID:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            try {
                int vehicleId = Integer.parseInt(result.get().trim());
                callVehicleTotalMaintenanceFunction(vehicleId);
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid Vehicle ID number.", Alert.AlertType.ERROR);
            }
        }
    }

    private void callVehicleTotalMaintenanceFunction(int vehicleId) {
        String query = "{? = CALL vehicle_total_maintenance(?)}";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             CallableStatement cstmt = conn.prepareCall(query)) {

            cstmt.registerOutParameter(1, Types.DECIMAL);
            cstmt.setInt(2, vehicleId);
            cstmt.execute();

            double totalCost = cstmt.getDouble(1);

            // Get vehicle details
            String vehicleDetails = getVehicleDetails(vehicleId);

            String content = "═══════════════════════════════════════════════════════════════════\n";
            content += "           TOTAL MAINTENANCE COST BY VEHICLE REPORT                      \n";
            content += "═══════════════════════════════════════════════════════════════════\n\n";
            content += vehicleDetails + "\n";
            content += "Total Maintenance Cost: $" + String.format("%.2f", totalCost) + "\n";
            content += "═══════════════════════════════════════════════════════════════════\n";

            // Also show detailed maintenance records
            content += "\n\n--- MAINTENANCE DETAILS ---\n";
            content += getVehicleMaintenanceDetails(vehicleId);

            showReportDialog("Vehicle Maintenance Cost Report", content);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not get maintenance cost: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private String getVehicleDetails(int vehicleId) {
        String query = "SELECT registration_number, vehicle_type, capacity FROM Vehicle WHERE vehicle_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return "Vehicle ID: " + vehicleId + "\n" +
                        "Registration: " + rs.getString("registration_number") + "\n" +
                        "Type: " + rs.getString("vehicle_type") + "\n" +
                        "Capacity: " + rs.getInt("capacity") + " kg\n";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Vehicle ID: " + vehicleId + " (Not Found)\n";
    }

    private String getVehicleMaintenanceDetails(int vehicleId) {
        String query = "SELECT maintenance_id, maintenance_type, maintenance_date, cost FROM Maintenance WHERE vehicle_id = ? ORDER BY maintenance_date DESC";
        StringBuilder details = new StringBuilder();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();

            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                details.append("─────────────────────────────────────────────────────────────────\n");
                details.append("Maintenance ID: ").append(rs.getInt("maintenance_id")).append("\n");
                details.append("Type: ").append(rs.getString("maintenance_type")).append("\n");
                details.append("Date: ").append(rs.getDate("maintenance_date")).append("\n");
                details.append("Cost: $").append(rs.getDouble("cost")).append("\n");
                details.append("─────────────────────────────────────────────────────────────────\n");
            }

            if (!hasRecords) {
                details.append("No maintenance records found for this vehicle.\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            details.append("Error loading maintenance details.\n");
        }

        return details.toString();
    }

    // ==================== END OF NEW FUNCTIONS ====================

    private void setupTableSelectionListener() {
        if (reportTable != null) {
            reportTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedReport = newVal;
                    if (updateButton != null) updateButton.setDisable(false);
                    if (deleteButton != null) deleteButton.setDisable(false);
                    loadReportToForm(newVal);
                } else {
                    selectedReport = null;
                    selectedReportId = null;
                    if (updateButton != null) updateButton.setDisable(true);
                    if (deleteButton != null) deleteButton.setDisable(true);
                    clearReportForm();
                }
            });
        }
    }

    private void loadReportToForm(Report report) {
        if (nameField != null) nameField.setText(report.getName());
        if (datePicker != null) datePicker.setValue(report.getDate());
        if (descriptionArea != null) descriptionArea.setText(report.getDescription());
        selectedReportId = getReportIdByNameAndDate(report.getName(), report.getDate());
    }

    private Integer getReportIdByNameAndDate(String name, LocalDate date) {
        String query = "SELECT report_id FROM Report WHERE name = ? AND date = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, name);
            pstmt.setDate(2, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("report_id");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void setupFieldListeners() {
        if (nameField != null) {
            nameField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && newVal.length() > 100) {
                    nameField.setText(newVal.substring(0, 100));
                }
            });
        }

        if (descriptionArea != null) {
            descriptionArea.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && newVal.length() > 500) {
                    descriptionArea.setText(newVal.substring(0, 500));
                }
            });
        }
    }

    private void loadStatistics() {
        loadTotalVehicles();
        loadTotalDrivers();
        loadTotalDeliveries();
        loadTotalReports();
    }

    private void loadTotalVehicles() {
        String query = "SELECT COUNT(*) as total FROM Vehicle";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                int total = rs.getInt("total");
                if (lv1 != null) {
                    lv1.getItems().clear();
                    lv1.getItems().add(String.valueOf(total));
                    lv1.getItems().add("Vehicles");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (lv1 != null) {
                lv1.getItems().clear();
                lv1.getItems().add("Error");
                lv1.getItems().add("Loading...");
            }
        }
    }

    private void loadTotalDrivers() {
        String query = "SELECT (SELECT COUNT(*) FROM FullTimeDriver) + (SELECT COUNT(*) FROM ContractDriver) as total";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                int total = rs.getInt("total");
                if (lv2 != null) {
                    lv2.getItems().clear();
                    lv2.getItems().add(String.valueOf(total));
                    lv2.getItems().add("Drivers");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (lv2 != null) {
                lv2.getItems().clear();
                lv2.getItems().add("Error");
                lv2.getItems().add("Loading...");
            }
        }
    }

    private void loadTotalDeliveries() {
        String query = "SELECT COUNT(*) as total FROM Delivery";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                int total = rs.getInt("total");
                if (lv3 != null) {
                    lv3.getItems().clear();
                    lv3.getItems().add(String.valueOf(total));
                    lv3.getItems().add("Deliveries");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (lv3 != null) {
                lv3.getItems().clear();
                lv3.getItems().add("Error");
                lv3.getItems().add("Loading...");
            }
        }
    }

    private void loadTotalReports() {
        String query = "SELECT COUNT(*) as total FROM Report";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                int total = rs.getInt("total");
                if (lv4 != null) {
                    lv4.getItems().clear();
                    lv4.getItems().add(String.valueOf(total));
                    lv4.getItems().add("Reports");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (lv4 != null) {
                lv4.getItems().clear();
                lv4.getItems().add("Error");
                lv4.getItems().add("Loading...");
            }
        }
    }

    private void loadTotalMaintenances() {
        String query = "SELECT COUNT(*) as total FROM Maintenance";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                int total = rs.getInt("total");
                if (lv5 != null) {
                    lv5.getItems().clear();
                    lv5.getItems().add(String.valueOf(total));
                    lv5.getItems().add("Maintenances");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (lv5 != null) {
                lv5.getItems().clear();
                lv5.getItems().add("Error");
                lv5.getItems().add("Loading...");
            }
        }
    }

    private void loadReportsFromDatabase() {
        String query = "SELECT report_id, name, date, description FROM Report ORDER BY date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            reportList.clear();

            while (rs.next()) {
                Report report = new Report(
                        rs.getString("name"),
                        rs.getDate("date").toLocalDate(),
                        rs.getString("description")
                );
                reportList.add(report);
            }

            if (reportTable != null) reportTable.setItems(reportList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load reports: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSendReport(ActionEvent event) {
        String name = nameField.getText().trim();
        LocalDate date = datePicker.getValue();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {
            showAlert("Validation Error", "Please enter a report name.", Alert.AlertType.WARNING);
            return;
        }

        if (date == null) {
            showAlert("Validation Error", "Please select a date.", Alert.AlertType.WARNING);
            return;
        }

        if (description.isEmpty()) {
            showAlert("Validation Error", "Please enter a description.", Alert.AlertType.WARNING);
            return;
        }

        saveReportToDatabase(name, date, description);
    }

    @FXML
    private void handleUpdateReport(ActionEvent event) {
        if (selectedReport == null) {
            showAlert("No Selection", "Please select a report to update.", Alert.AlertType.WARNING);
            return;
        }

        String name = nameField.getText().trim();
        LocalDate date = datePicker.getValue();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {
            showAlert("Validation Error", "Please enter a report name.", Alert.AlertType.WARNING);
            return;
        }

        if (date == null) {
            showAlert("Validation Error", "Please select a date.", Alert.AlertType.WARNING);
            return;
        }

        if (description.isEmpty()) {
            showAlert("Validation Error", "Please enter a description.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Update Report");
        confirmAlert.setHeaderText("Confirm Update");
        confirmAlert.setContentText("Are you sure you want to update this report?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            updateReportInDatabase(name, date, description);
        }
    }

    @FXML
    private void handleDeleteReport(ActionEvent event) {
        if (selectedReport == null) {
            showAlert("No Selection", "Please select a report to delete.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Report");
        confirmAlert.setHeaderText("Confirm Deletion");
        confirmAlert.setContentText("Are you sure you want to delete the report: " + selectedReport.getName() + "?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            deleteReportFromDatabase();
        }
    }

    private void saveReportToDatabase(String reportName, LocalDate reportDate, String description) {
        String query = "INSERT INTO Report (name, date, description) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, reportName);
            pstmt.setDate(2, Date.valueOf(reportDate));
            pstmt.setString(3, description);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int reportId = generatedKeys.getInt(1);
                    showAlert("Success", "Report submitted successfully! Report ID: " + reportId, Alert.AlertType.INFORMATION);
                }

                clearReportForm();
                loadReportsFromDatabase();
                loadTotalReports();

            } else {
                showAlert("Error", "Failed to submit report.", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not save report: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updateReportInDatabase(String reportName, LocalDate reportDate, String description) {
        if (selectedReportId == null) {
            showAlert("Error", "Could not identify the report to update.", Alert.AlertType.ERROR);
            return;
        }

        String query = "UPDATE Report SET name = ?, date = ?, description = ? WHERE report_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, reportName);
            pstmt.setDate(2, Date.valueOf(reportDate));
            pstmt.setString(3, description);
            pstmt.setInt(4, selectedReportId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                showAlert("Success", "Report updated successfully!", Alert.AlertType.INFORMATION);

                clearReportForm();
                if (reportTable != null) reportTable.getSelectionModel().clearSelection();
                selectedReport = null;
                selectedReportId = null;

                loadReportsFromDatabase();
                loadTotalReports();

                if (updateButton != null) updateButton.setDisable(true);
                if (deleteButton != null) deleteButton.setDisable(true);
            } else {
                showAlert("Error", "Failed to update report.", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not update report: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void deleteReportFromDatabase() {
        if (selectedReportId == null) {
            showAlert("Error", "Could not identify the report to delete.", Alert.AlertType.ERROR);
            return;
        }

        String query = "DELETE FROM Report WHERE report_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selectedReportId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                showAlert("Success", "Report deleted successfully!", Alert.AlertType.INFORMATION);

                clearReportForm();
                if (reportTable != null) reportTable.getSelectionModel().clearSelection();
                selectedReport = null;
                selectedReportId = null;

                loadReportsFromDatabase();
                loadTotalReports();

                if (updateButton != null) updateButton.setDisable(true);
                if (deleteButton != null) deleteButton.setDisable(true);
            } else {
                showAlert("Error", "Failed to delete report.", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not delete report: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleCancelReport(ActionEvent event) {
        if (selectedReport != null) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Clear Form");
            confirmAlert.setHeaderText("Confirm Clear");
            confirmAlert.setContentText("Are you sure you want to clear the form? Unsaved changes will be lost.");

            Optional<ButtonType> result = confirmAlert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                clearReportForm();
                if (reportTable != null) reportTable.getSelectionModel().clearSelection();
                selectedReport = null;
                selectedReportId = null;
                if (updateButton != null) updateButton.setDisable(true);
                if (deleteButton != null) deleteButton.setDisable(true);
                showAlert("Cleared", "Form has been cleared.", Alert.AlertType.INFORMATION);
            }
        } else {
            clearReportForm();
            showAlert("Cleared", "Form has been cleared.", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadStatistics();
        loadReportsFromDatabase();
        loadTotalMaintenances();
        showAlert("Refreshed", "All data has been refreshed.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleViewActiveDeliveries(ActionEvent event) {
        String query = "SELECT * FROM Active_Deliveries_View ORDER BY delivery_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                    ACTIVE DELIVERIES REPORT                        \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Delivery ID: ").append(rs.getInt("delivery_id")).append("\n");
                content.append("Date: ").append(rs.getDate("delivery_date")).append("\n");
                content.append("Client: ").append(rs.getString("client_name")).append("\n");
                content.append("Vehicle: ").append(rs.getString("registration_number")).append("\n");
                content.append("Status: ").append(rs.getString("delivery_status")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No active deliveries found.\n");
            }

            showReportDialog("Active Deliveries Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load active deliveries: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewDriverWorkload(ActionEvent event) {
        String query = "SELECT * FROM Driver_Workload_View ORDER BY number_of_deliveries DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                   DRIVER WORKLOAD REPORT                           \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Driver ID: ").append(rs.getInt("person_id")).append("\n");
                content.append("Driver Name: ").append(rs.getString("driver_name")).append("\n");
                content.append("Deliveries: ").append(rs.getInt("number_of_deliveries")).append("\n");
                content.append("Total Hours: ").append(rs.getDouble("total_hours_worked")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No driver workload data found.\n");
            }

            showReportDialog("Driver Workload Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load driver workload: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewDeliveryLogs(ActionEvent event) {
        String query = "SELECT * FROM delivery_log ORDER BY log_date DESC LIMIT 50";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                    DELIVERY LOGS REPORT                            \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Log ID: ").append(rs.getInt("Log_id")).append("\n");
                content.append("Delivery ID: ").append(rs.getInt("delivery_id")).append("\n");
                content.append("Log Date: ").append(rs.getDate("log_date")).append("\n");
                content.append("Description: ").append(rs.getString("description")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No delivery logs found.\n");
            }

            showReportDialog("Delivery Logs Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load delivery logs: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewCompletedDeliveries(ActionEvent event) {
        String query = "SELECT * FROM Delivery WHERE delivery_status = 'Completed' ORDER BY delivery_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                  COMPLETED DELIVERIES REPORT                       \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Delivery ID: ").append(rs.getInt("delivery_id")).append("\n");
                content.append("Date: ").append(rs.getDate("delivery_date")).append("\n");
                content.append("Origin: ").append(rs.getString("origin")).append("\n");
                content.append("Destination: ").append(rs.getString("destination")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No completed deliveries found.\n");
            }

            showReportDialog("Completed Deliveries Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load completed deliveries: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewPendingDeliveries(ActionEvent event) {
        String query = "SELECT * FROM Delivery WHERE delivery_status IN ('Scheduled', 'In Transit', 'Delayed') ORDER BY delivery_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                   PENDING DELIVERIES REPORT                        \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Delivery ID: ").append(rs.getInt("delivery_id")).append("\n");
                content.append("Date: ").append(rs.getDate("delivery_date")).append("\n");
                content.append("Origin: ").append(rs.getString("origin")).append("\n");
                content.append("Destination: ").append(rs.getString("destination")).append("\n");
                content.append("Status: ").append(rs.getString("delivery_status")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No pending deliveries found.\n");
            }

            showReportDialog("Pending Deliveries Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load pending deliveries: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewVehicleMaintenance(ActionEvent event) {
        String query = "SELECT m.*, v.registration_number FROM Maintenance m JOIN Vehicle v ON m.vehicle_id = v.vehicle_id ORDER BY m.maintenance_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                VEHICLE MAINTENANCE REPORT                          \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Maintenance ID: ").append(rs.getInt("maintenance_id")).append("\n");
                content.append("Vehicle: ").append(rs.getString("registration_number")).append("\n");
                content.append("Type: ").append(rs.getString("maintenance_type")).append("\n");
                content.append("Date: ").append(rs.getDate("maintenance_date")).append("\n");
                content.append("Cost: $").append(rs.getDouble("cost")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No maintenance records found.\n");
            }

            showReportDialog("Vehicle Maintenance Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load maintenance records: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewDriverAssignment(ActionEvent event) {
        String query = "SELECT da.*, p.full_name FROM Driver_Assignment da JOIN Person p ON da.person_id = p.person_id ORDER BY da.assignment_id DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                  DRIVER ASSIGNMENTS REPORT                         \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Assignment ID: ").append(rs.getInt("assignment_id")).append("\n");
                content.append("Driver: ").append(rs.getString("full_name")).append("\n");
                content.append("Delivery ID: ").append(rs.getInt("delivery_id")).append("\n");
                content.append("Role: ").append(rs.getString("role")).append("\n");
                content.append("Hours Worked: ").append(rs.getDouble("hours_worked")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No driver assignments found.\n");
            }

            showReportDialog("Driver Assignments Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load driver assignments: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleViewDepotReport(ActionEvent event) {
        String query = "SELECT d.depot_id, d.depot_name, d.location, COUNT(v.vehicle_id) as vehicle_count " +
                "FROM Depot d LEFT JOIN Vehicle v ON d.depot_id = v.depot_id GROUP BY d.depot_id";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            StringBuilder content = new StringBuilder();
            content.append("═══════════════════════════════════════════════════════════════════\n");
            content.append("                     DEPOT REPORT                                   \n");
            content.append("═══════════════════════════════════════════════════════════════════\n\n");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                content.append("─────────────────────────────────────────────────────────────────\n");
                content.append("Depot ID: ").append(rs.getInt("depot_id")).append("\n");
                content.append("Depot Name: ").append(rs.getString("depot_name")).append("\n");
                content.append("Location: ").append(rs.getString("location")).append("\n");
                content.append("Vehicles: ").append(rs.getInt("vehicle_count")).append("\n");
                content.append("─────────────────────────────────────────────────────────────────\n\n");
            }

            if (!hasData) {
                content.append("No depots found.\n");
            }

            showReportDialog("Depot Report", content.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load depot report: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void clearReportForm() {
        if (nameField != null) nameField.clear();
        if (datePicker != null) datePicker.setValue(LocalDate.now());
        if (descriptionArea != null) descriptionArea.clear();
        if (nameField != null) nameField.requestFocus();
    }

    private void showReportDialog(String title, String content) {
        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setPrefHeight(500);
        textArea.setPrefWidth(650);
        textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(textArea);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleMainMenu(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainMenu.fxml"));
            Parent root = loader.load();

            MainMenuController mainMenuController = loader.getController();
            mainMenuController.setUserRole(userRole, "");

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
                stage.setTitle("Login");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Could not load Login Screen: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    public void setUserRole(String role) {
        this.userRole = role;
        if ("viewer".equalsIgnoreCase(role)) {
            if (sendButton != null) sendButton.setDisable(true);
            if (updateButton != null) updateButton.setDisable(true);
            if (deleteButton != null) deleteButton.setDisable(true);
        }
    }

    // Report model class for TableView
    public static class Report {
        private final String name;
        private final LocalDate date;
        private final String description;

        public Report(String name, LocalDate date, String description) {
            this.name = name;
            this.date = date;
            this.description = description;
        }

        public String getName() { return name; }
        public LocalDate getDate() { return date; }
        public String getDescription() { return description; }
    }
}