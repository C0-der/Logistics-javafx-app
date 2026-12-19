package tsiupackages.logistics;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

public class DriverController {

    @FXML
    private Button showDriversBtn;

    @FXML
    private Button assignDeliveryBtn;

    @FXML
    private Button signOutBtn;

    @FXML
    private Button mainMenuBtn;

    @FXML
    private Button addDriverBtn;

    @FXML
    private Button updateDriverBtn;

    @FXML
    private Button deleteDriverBtn;

    @FXML
    private TableView<Driver> driversTable;

    @FXML
    private TableColumn<Driver, Integer> idCol;

    @FXML
    private TableColumn<Driver, String> nameCol;

    @FXML
    private TableColumn<Driver, String> typeCol;

    @FXML
    private TableColumn<Driver, String> phoneCol;

    @FXML
    private TableColumn<Driver, String> addressCol;

    @FXML
    private TableColumn<Driver, String> dobCol;

    @FXML
    private TextField searchField;

    private ObservableList<Driver> driversData = FXCollections.observableArrayList();
    private FilteredList<Driver> filteredDrivers;
    private String userRole;
    private String userName;

    @FXML
    public void initialize() {
        setupDriverTableColumns();
        filteredDrivers = new FilteredList<>(driversData, driver -> true);
        SortedList<Driver> sortedDrivers = new SortedList<>(filteredDrivers);
        sortedDrivers.comparatorProperty().bind(driversTable.comparatorProperty());
        driversTable.setItems(sortedDrivers);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterDrivers(newValue));
        showDriversInTableView();
    }

    private void filterDrivers(String query) {
        String filter = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        filteredDrivers.setPredicate(driver -> filter.isEmpty()
                || driver.getFullName().toLowerCase(java.util.Locale.ROOT).contains(filter)
                || driver.getPhone().toLowerCase(java.util.Locale.ROOT).contains(filter)
                || driver.getDriverType().toLowerCase(java.util.Locale.ROOT).contains(filter));
    }

    private void setupDriverTableColumns() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("personId"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("driverType"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        dobCol.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
    }

    @FXML
    private void handleDriversButton(ActionEvent event) {
        showDriversInTableView();
    }

    @FXML
    private void handleAssignButton(ActionEvent event) {
        assignDriverToDelivery();
    }

    @FXML
    private void handleMainMenuButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainMenu.fxml"));
            Parent root = loader.load();
            MainMenuController controller = loader.getController();
            controller.setUserRole(userRole, userName);
            Stage stage = (Stage) mainMenuBtn.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 780));
            stage.setTitle("LogisticsApp - Operations");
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
                Stage stage = (Stage) signOutBtn.getScene().getWindow();
                Parent root = FXMLLoader.load(getClass().getResource("Login Screen.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("LogisticsApp - Sign in");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Could not load Login Screen: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleAddDriver(ActionEvent event) {
        showAddDriverDialog();
    }

    @FXML
    private void handleUpdateDriver(ActionEvent event) {
        updateDriver();
    }

    @FXML
    private void handleDeleteDriver(ActionEvent event) {
        fireDriver();
    }

    private void showDriversInTableView() {
        driversData.clear();
        // Query that joins Person with both FullTimeDriver and ContractDriver
        String query =
                "SELECT p.person_id, p.full_name, p.phone, p.address, p.date_of_birth, " +
                        "'Full-Time' as driver_type " +
                        "FROM Person p " +
                        "JOIN FullTimeDriver ftd ON p.person_id = ftd.person_id " +
                        "UNION " +
                        "SELECT p.person_id, p.full_name, p.phone, p.address, p.date_of_birth, " +
                        "'Contract' as driver_type " +
                        "FROM Person p " +
                        "JOIN ContractDriver cd ON p.person_id = cd.person_id " +
                        "ORDER BY full_name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Driver driver = new Driver(
                        rs.getInt("person_id"),
                        rs.getString("full_name"),
                        rs.getString("driver_type"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getDate("date_of_birth") != null ? rs.getDate("date_of_birth").toLocalDate().toString() : ""
                );
                driversData.add(driver);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not fetch drivers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAddDriverDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Driver");
        dialog.setHeaderText("Enter Driver Information");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Full-Time", "Contract");
        typeCombo.setValue("Full-Time");

        // Full-Time specific fields
        TextField employeeNumberField = new TextField();
        employeeNumberField.setPromptText("Employee Number");
        TextField salaryField = new TextField();
        salaryField.setPromptText("Salary");
        TextField hireDateField = new TextField();
        hireDateField.setPromptText("Hire Date (YYYY-MM-DD)");
        hireDateField.setText(LocalDate.now().toString());

        // Contract specific fields
        TextField contractNumberField = new TextField();
        contractNumberField.setPromptText("Contract Number");
        TextField hourlyRateField = new TextField();
        hourlyRateField.setPromptText("Hourly Rate");

        // Show/hide fields based on driver type
        typeCombo.setOnAction(e -> {
            boolean isFullTime = typeCombo.getValue().equals("Full-Time");
            employeeNumberField.setVisible(isFullTime);
            salaryField.setVisible(isFullTime);
            hireDateField.setVisible(isFullTime);
            contractNumberField.setVisible(!isFullTime);
            hourlyRateField.setVisible(!isFullTime);
        });

        // Initial visibility
        employeeNumberField.setVisible(true);
        salaryField.setVisible(true);
        hireDateField.setVisible(true);
        contractNumberField.setVisible(false);
        hourlyRateField.setVisible(false);

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Address:"), 0, 1);
        grid.add(addressField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Date of Birth:"), 0, 3);
        grid.add(dobPicker, 1, 3);
        grid.add(new Label("Driver Type:"), 0, 4);
        grid.add(typeCombo, 1, 4);

        // Full-Time fields
        grid.add(new Label("Employee Number:"), 0, 5);
        grid.add(employeeNumberField, 1, 5);
        grid.add(new Label("Salary:"), 0, 6);
        grid.add(salaryField, 1, 6);
        grid.add(new Label("Hire Date:"), 0, 7);
        grid.add(hireDateField, 1, 7);

        // Contract fields (same positions, visibility toggled)
        grid.add(new Label("Contract Number:"), 0, 5);
        grid.add(contractNumberField, 1, 5);
        grid.add(new Label("Hourly Rate:"), 0, 6);
        grid.add(hourlyRateField, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Connection conn = null;
            try {
                conn = DatabaseConfig.getConnection();
                conn.setAutoCommit(false);

                // Validate required fields
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Validation Error", "Name is required.", Alert.AlertType.ERROR);
                    conn.rollback();
                    return;
                }

                if (addressField.getText().trim().isEmpty()) {
                    showAlert("Validation Error", "Address is required.", Alert.AlertType.ERROR);
                    conn.rollback();
                    return;
                }

                if (phoneField.getText().trim().isEmpty()) {
                    showAlert("Validation Error", "Phone is required.", Alert.AlertType.ERROR);
                    conn.rollback();
                    return;
                }

                if (dobPicker.getValue() == null) {
                    showAlert("Validation Error", "Date of Birth is required.", Alert.AlertType.ERROR);
                    conn.rollback();
                    return;
                }

                // Insert into Person table
                String personQuery = "INSERT INTO Person (full_name, address, phone, date_of_birth) VALUES (?, ?, ?, ?)";
                int personId = -1;

                try (PreparedStatement pstmt = conn.prepareStatement(personQuery, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, nameField.getText().trim());
                    pstmt.setString(2, addressField.getText().trim());
                    pstmt.setString(3, phoneField.getText().trim());
                    pstmt.setDate(4, Date.valueOf(dobPicker.getValue()));
                    int affectedRows = pstmt.executeUpdate();

                    if (affectedRows == 0) {
                        throw new SQLException("Creating person failed, no rows affected.");
                    }

                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            personId = generatedKeys.getInt(1);
                        } else {
                            throw new SQLException("Creating person failed, no ID obtained.");
                        }
                    }
                }

                // Insert into specific driver type table based on selection
                if ("Full-Time".equals(typeCombo.getValue())) {
                    // Validate Full-Time fields
                    if (employeeNumberField.getText().trim().isEmpty()) {
                        showAlert("Validation Error", "Employee Number is required.", Alert.AlertType.ERROR);
                        conn.rollback();
                        return;
                    }
                    if (salaryField.getText().trim().isEmpty()) {
                        showAlert("Validation Error", "Salary is required.", Alert.AlertType.ERROR);
                        conn.rollback();
                        return;
                    }

                    double salary = Double.parseDouble(salaryField.getText().trim());
                    if (salary <= 0) {
                        showAlert("Validation Error", "Salary must be greater than 0.", Alert.AlertType.ERROR);
                        conn.rollback();
                        return;
                    }

                    String fullTimeQuery = "INSERT INTO FullTimeDriver (person_id, employee_number, salary, hire_date) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(fullTimeQuery)) {
                        pstmt.setInt(1, personId);
                        pstmt.setString(2, employeeNumberField.getText().trim());
                        pstmt.setDouble(3, salary);
                        pstmt.setDate(4, Date.valueOf(hireDateField.getText().trim()));
                        pstmt.executeUpdate();
                    }
                } else { // Contract driver
                    // Validate Contract fields
                    if (contractNumberField.getText().trim().isEmpty()) {
                        showAlert("Validation Error", "Contract Number is required.", Alert.AlertType.ERROR);
                        conn.rollback();
                        return;
                    }
                    if (hourlyRateField.getText().trim().isEmpty()) {
                        showAlert("Validation Error", "Hourly Rate is required.", Alert.AlertType.ERROR);
                        conn.rollback();
                        return;
                    }

                    double hourlyRate = Double.parseDouble(hourlyRateField.getText().trim());
                    if (hourlyRate <= 0) {
                        showAlert("Validation Error", "Hourly Rate must be greater than 0.", Alert.AlertType.ERROR);
                        conn.rollback();
                        return;
                    }

                    String contractQuery = "INSERT INTO ContractDriver (person_id, contract_number, hourly_rate) VALUES (?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(contractQuery)) {
                        pstmt.setInt(1, personId);
                        pstmt.setString(2, contractNumberField.getText().trim());
                        pstmt.setDouble(3, hourlyRate);
                        pstmt.executeUpdate();
                    }
                }

                conn.commit();
                showAlert("Success", "Driver added successfully!", Alert.AlertType.INFORMATION);
                showDriversInTableView();

            } catch (SQLException e) {
                e.printStackTrace();
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException rollbackEx) {
                        rollbackEx.printStackTrace();
                    }
                }
                showAlert("Database Error", "Failed to add driver: " + e.getMessage(), Alert.AlertType.ERROR);
            } catch (NumberFormatException e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException rollbackEx) {
                        rollbackEx.printStackTrace();
                    }
                }
                showAlert("Error", "Invalid number format: " + e.getMessage(), Alert.AlertType.ERROR);
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void assignDriverToDelivery() {
        Driver selectedDriver = driversTable.getSelectionModel().getSelectedItem();
        if (selectedDriver == null) {
            showAlert("No Selection", "Please select a driver from the table first.", Alert.AlertType.WARNING);
            return;
        }

        int personId = selectedDriver.getPersonId();
        String driverType = selectedDriver.getDriverType();

        // Determine the role value based on driver type
        String role;
        if ("Full-Time".equals(driverType)) {
            role = "Full Time Driver";
        } else {
            role = "Contract Driver";
        }

        // Get delivery ID from user
        TextInputDialog deliveryDialog = new TextInputDialog();
        deliveryDialog.setTitle("Assign Driver to Delivery");
        deliveryDialog.setHeaderText("Assign Driver: " + selectedDriver.getFullName());
        deliveryDialog.setContentText("Enter Delivery ID:");

        Optional<String> deliveryResult = deliveryDialog.showAndWait();
        if (deliveryResult.isPresent() && !deliveryResult.get().trim().isEmpty()) {
            int deliveryId;
            try {
                deliveryId = Integer.parseInt(deliveryResult.get().trim());
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Delivery ID must be a number.", Alert.AlertType.ERROR);
                return;
            }

            if (!deliveryExists(deliveryId)) {
                showAlert("Invalid Delivery", "Delivery ID " + deliveryId + " does not exist.", Alert.AlertType.ERROR);
                return;
            }

            // Get hours worked
            TextInputDialog hoursDialog = new TextInputDialog();
            hoursDialog.setTitle("Hours Worked");
            hoursDialog.setHeaderText("Enter hours worked for this delivery");
            hoursDialog.setContentText("Hours worked:");

            Optional<String> hoursResult = hoursDialog.showAndWait();
            if (!hoursResult.isPresent() || hoursResult.get().trim().isEmpty()) {
                showAlert("Cancelled", "Hours worked is required.", Alert.AlertType.WARNING);
                return;
            }

            double hoursWorked;
            try {
                hoursWorked = Double.parseDouble(hoursResult.get().trim());
                if (hoursWorked <= 0) {
                    showAlert("Invalid Input", "Hours worked must be greater than 0.", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid number for hours worked.", Alert.AlertType.ERROR);
                return;
            }

            // Call the stored procedure - using p_hours_worked as parameter name
            String callProcedure = "{CALL assign_driver_to_delivery(?, ?, ?, ?)}";

            try (Connection conn = DatabaseConfig.getConnection();
                 CallableStatement cstmt = conn.prepareCall(callProcedure)) {

                cstmt.setInt(1, personId);
                cstmt.setInt(2, deliveryId);
                cstmt.setString(3, role);
                cstmt.setDouble(4, hoursWorked);  // This maps to p_hours_worked in the procedure

                cstmt.execute();
                showAlert("Success", "Driver " + selectedDriver.getFullName() + " (" + role + ") has been assigned to delivery " + deliveryId,
                        Alert.AlertType.INFORMATION);

            } catch (SQLException e) {
                e.printStackTrace();
                if (e.getMessage().contains("Duplicate")) {
                    showAlert("Error", "This driver is already assigned to this delivery.", Alert.AlertType.ERROR);
                } else if (e.getMessage().contains("Data truncated")) {
                    showAlert("Error", "Invalid role value. Please contact administrator.", Alert.AlertType.ERROR);
                } else if (e.getMessage().contains("hours worked must be greater")) {
                    showAlert("Error", "Hours worked must be greater than 0.", Alert.AlertType.ERROR);
                } else {
                    showAlert("Database Error", "Could not assign driver: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        }
    }

    private boolean deliveryExists(int deliveryId) {
        String query = "SELECT 1 FROM Delivery WHERE delivery_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, deliveryId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    private void updateDriver() {
        Driver selectedDriver = driversTable.getSelectionModel().getSelectedItem();
        if (selectedDriver == null) {
            showAlert("No Selection", "Please select a driver from the table first.", Alert.AlertType.WARNING);
            return;
        }

        int personId = selectedDriver.getPersonId();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Driver");
        dialog.setHeaderText("Update Driver Information: " + selectedDriver.getFullName());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        TextField addressField = new TextField();
        TextField phoneField = new TextField();
        DatePicker dobPicker = new DatePicker();

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Address:"), 0, 1);
        grid.add(addressField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Date of Birth:"), 0, 3);
        grid.add(dobPicker, 1, 3);

        try (Connection conn = DatabaseConfig.getConnection()) {
            String loadQuery = "SELECT full_name, address, phone, date_of_birth FROM Person WHERE person_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(loadQuery)) {
                pstmt.setInt(1, personId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    nameField.setText(rs.getString("full_name"));
                    addressField.setText(rs.getString("address"));
                    phoneField.setText(rs.getString("phone"));
                    Date dob = rs.getDate("date_of_birth");
                    if (dob != null) dobPicker.setValue(dob.toLocalDate());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String updateQuery = "UPDATE Person SET full_name = ?, address = ?, phone = ?, date_of_birth = ? WHERE person_id = ?";

            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {

                pstmt.setString(1, nameField.getText().trim());
                pstmt.setString(2, addressField.getText().trim());
                pstmt.setString(3, phoneField.getText().trim());
                pstmt.setDate(4, Date.valueOf(dobPicker.getValue()));
                pstmt.setInt(5, personId);

                pstmt.executeUpdate();
                showAlert("Success", "Driver information has been updated.", Alert.AlertType.INFORMATION);
                showDriversInTableView();

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert("Database Error", "Could not update driver: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void fireDriver() {
        Driver selectedDriver = driversTable.getSelectionModel().getSelectedItem();
        if (selectedDriver == null) {
            showAlert("No Selection", "Please select a driver from the table first.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Driver");
        confirmAlert.setHeaderText("Confirm Deletion");
        confirmAlert.setContentText("Are you sure you want to delete " + selectedDriver.getFullName() + "?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int personId = selectedDriver.getPersonId();
            String driverType = selectedDriver.getDriverType();

            Connection conn = null;
            try {
                conn = DatabaseConfig.getConnection();
                conn.setAutoCommit(false);

                // Delete from specific driver table first
                String deleteDriverQuery = driverType.equals("Full-Time") ?
                        "DELETE FROM FullTimeDriver WHERE person_id = ?" :
                        "DELETE FROM ContractDriver WHERE person_id = ?";

                try (PreparedStatement pstmt = conn.prepareStatement(deleteDriverQuery)) {
                    pstmt.setInt(1, personId);
                    pstmt.executeUpdate();
                }

                // Delete from Person table
                try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Person WHERE person_id = ?")) {
                    pstmt.setInt(1, personId);
                    pstmt.executeUpdate();
                }

                conn.commit();
                showAlert("Success", "Driver has been deleted successfully.", Alert.AlertType.INFORMATION);
                showDriversInTableView();

            } catch (SQLException e) {
                e.printStackTrace();
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException rollbackEx) {
                        rollbackEx.printStackTrace();
                    }
                }
                showAlert("Database Error", "Could not delete driver: " + e.getMessage(), Alert.AlertType.ERROR);
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void setUserRole(String userRole, String userName) {
        this.userRole = userRole;
        this.userName = userName;
        boolean readOnly = !"admin".equalsIgnoreCase(userRole);
        assignDeliveryBtn.setDisable(readOnly);
        addDriverBtn.setDisable(readOnly);
        updateDriverBtn.setDisable(readOnly);
        deleteDriverBtn.setDisable(readOnly);
    }

    // Driver Model Class
    public static class Driver {
        private final int personId;
        private final String fullName;
        private final String driverType;
        private final String phone;
        private final String address;
        private final String dateOfBirth;

        public Driver(int personId, String fullName, String driverType, String phone, String address, String dateOfBirth) {
            this.personId = personId;
            this.fullName = fullName;
            this.driverType = driverType;
            this.phone = phone;
            this.address = address;
            this.dateOfBirth = dateOfBirth;
        }

        public int getPersonId() { return personId; }
        public String getFullName() { return fullName; }
        public String getDriverType() { return driverType; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getDateOfBirth() { return dateOfBirth; }
    }
}