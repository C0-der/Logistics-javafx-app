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

public class TripController {

    @FXML
    private ImageView img;

    @FXML
    private ListView<String> listview;

    @FXML
    private Label lbl1, lbl2, lbl3, lbl4, lbl5, lbl6, lbl7;

    @FXML
    private Button mainMenuButton, signOut, tripsButton;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ttlogisticsdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "N12v11a2j1";

    private ObservableList<Delivery> deliveryList = FXCollections.observableArrayList();
    private ObservableList<Depot> depotList = FXCollections.observableArrayList();
    private ObservableList<DriverAssignment> assignmentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        listview.setOnMouseClicked(event -> {
            String selected = listview.getSelectionModel().getSelectedItem();
            if (selected != null && selected.equals("Click 'Manage Trips' to view and manage deliveries")) {
                showTripManagementDialog();
            }
        });
    }

    @FXML
    private void handleTripsButton(ActionEvent event) {
        showTripManagementDialog();
    }

    @FXML
    private void handleManageDepotButton(ActionEvent event) {
        showDepotManagementDialog();
    }

    private void showDepotManagementDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Depot Management");
        dialog.setHeaderText("Manage Depots");

        Pane depotPane = createDepotManagementPane();
        dialog.getDialogPane().setContent(depotPane);
        dialog.getDialogPane().setPrefWidth(800);
        dialog.getDialogPane().setPrefHeight(600);

        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        dialog.showAndWait();
    }

    @FXML
    private void handleMainMenuButton(ActionEvent event) {
        try {
            Stage stage = (Stage) mainMenuButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("MainMenu.fxml"));
            stage.setScene(new Scene(root));
            stage.setTitle("Main Menu");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not load Main Menu: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSignOut(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Sign Out");
        confirmAlert.setHeaderText("Confirm Sign Out");
        confirmAlert.setContentText("Are you sure you want to sign out?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Stage stage = (Stage) signOut.getScene().getWindow();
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

    private void showTripManagementDialog() {
        TabPane tabPane = new TabPane();

        Tab deliveryTab = new Tab("Delivery Management");
        deliveryTab.setClosable(false);
        deliveryTab.setContent(createDeliveryManagementPane());

        Tab assignmentTab = new Tab("Driver Assignments");
        assignmentTab.setClosable(false);
        assignmentTab.setContent(createDriverAssignmentPane());

        Tab depotTab = new Tab("Depot Management");
        depotTab.setClosable(false);
        depotTab.setContent(createDepotManagementPane());

        tabPane.getTabs().addAll(deliveryTab, assignmentTab, depotTab);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Trip Management System");
        dialog.setHeaderText("Manage Deliveries, Driver Assignments, and Depots");
        dialog.getDialogPane().setContent(tabPane);
        dialog.getDialogPane().setPrefWidth(1000);
        dialog.getDialogPane().setPrefHeight(750);

        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        dialog.showAndWait();
    }

    private Pane createDeliveryManagementPane() {
        Pane pane = new Pane();
        pane.setPrefSize(980, 650);

        TableView<Delivery> tableView = createDeliveryTableView();
        tableView.setLayoutX(10);
        tableView.setLayoutY(10);
        tableView.setPrefSize(960, 450);

        Button addBtn = new Button("Add Delivery");
        addBtn.setLayoutX(10);
        addBtn.setLayoutY(470);
        addBtn.setPrefWidth(120);
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button editBtn = new Button("Update Status");
        editBtn.setLayoutX(140);
        editBtn.setLayoutY(470);
        editBtn.setPrefWidth(120);
        editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        Button cancelBtn = new Button("Cancel Delivery");
        cancelBtn.setLayoutX(270);
        cancelBtn.setLayoutY(470);
        cancelBtn.setPrefWidth(120);
        cancelBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");

        Button deleteBtn = new Button("Delete Delivery");
        deleteBtn.setLayoutX(400);
        deleteBtn.setLayoutY(470);
        deleteBtn.setPrefWidth(120);
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setLayoutX(530);
        refreshBtn.setLayoutY(470);
        refreshBtn.setPrefWidth(120);

        Label filterLabel = new Label("Filter by Status:");
        filterLabel.setLayoutX(10);
        filterLabel.setLayoutY(510);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Scheduled", "In Transit", "Delivered", "Cancelled", "Delayed");
        statusFilter.setValue("All");
        statusFilter.setLayoutX(120);
        statusFilter.setLayoutY(505);
        statusFilter.setPrefWidth(150);

        Button applyFilterBtn = new Button("Apply Filter");
        applyFilterBtn.setLayoutX(280);
        applyFilterBtn.setLayoutY(505);
        applyFilterBtn.setPrefWidth(100);

        loadDeliveriesIntoTable(tableView, null);

        addBtn.setOnAction(e -> showAddDeliveryDialog(tableView, statusFilter.getValue().equals("All") ? null : statusFilter.getValue()));
        editBtn.setOnAction(e -> {
            Delivery selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showUpdateStatusDialog(selected, tableView, statusFilter.getValue().equals("All") ? null : statusFilter.getValue());
            } else {
                showAlert("No Selection", "Please select a delivery to update.", Alert.AlertType.WARNING);
            }
        });
        cancelBtn.setOnAction(e -> {
            Delivery selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                cancelDelivery(selected, tableView, statusFilter.getValue().equals("All") ? null : statusFilter.getValue());
            } else {
                showAlert("No Selection", "Please select a delivery to cancel.", Alert.AlertType.WARNING);
            }
        });
        deleteBtn.setOnAction(e -> {
            Delivery selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteDelivery(selected, tableView, statusFilter.getValue().equals("All") ? null : statusFilter.getValue());
            } else {
                showAlert("No Selection", "Please select a delivery to delete.", Alert.AlertType.WARNING);
            }
        });
        refreshBtn.setOnAction(e -> loadDeliveriesIntoTable(tableView, statusFilter.getValue().equals("All") ? null : statusFilter.getValue()));
        applyFilterBtn.setOnAction(e -> loadDeliveriesIntoTable(tableView, statusFilter.getValue().equals("All") ? null : statusFilter.getValue()));

        pane.getChildren().addAll(tableView, addBtn, editBtn, cancelBtn, deleteBtn, refreshBtn, filterLabel, statusFilter, applyFilterBtn);

        return pane;
    }

    private Pane createDriverAssignmentPane() {
        Pane pane = new Pane();
        pane.setPrefSize(980, 650);

        TableView<DriverAssignment> tableView = new TableView<>();
        tableView.setLayoutX(10);
        tableView.setLayoutY(10);
        tableView.setPrefSize(960, 450);

        TableColumn<DriverAssignment, Integer> assignmentIdCol = new TableColumn<>("Assignment ID");
        assignmentIdCol.setCellValueFactory(new PropertyValueFactory<>("assignmentId"));
        assignmentIdCol.setPrefWidth(100);

        TableColumn<DriverAssignment, Integer> personIdCol = new TableColumn<>("Driver ID");
        personIdCol.setCellValueFactory(new PropertyValueFactory<>("personId"));
        personIdCol.setPrefWidth(100);

        TableColumn<DriverAssignment, String> driverNameCol = new TableColumn<>("Driver Name");
        driverNameCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        driverNameCol.setPrefWidth(200);

        TableColumn<DriverAssignment, Integer> deliveryIdCol = new TableColumn<>("Delivery ID");
        deliveryIdCol.setCellValueFactory(new PropertyValueFactory<>("deliveryId"));
        deliveryIdCol.setPrefWidth(100);

        TableColumn<DriverAssignment, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(120);

        TableColumn<DriverAssignment, Double> hoursWorkedCol = new TableColumn<>("Hours Worked");
        hoursWorkedCol.setCellValueFactory(new PropertyValueFactory<>("hoursWorked"));
        hoursWorkedCol.setPrefWidth(100);

        tableView.getColumns().addAll(assignmentIdCol, personIdCol, driverNameCol, deliveryIdCol, roleCol, hoursWorkedCol);

        Button assignBtn = new Button("Assign Driver");
        assignBtn.setLayoutX(10);
        assignBtn.setLayoutY(470);
        assignBtn.setPrefWidth(150);
        assignBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setLayoutX(170);
        refreshBtn.setLayoutY(470);
        refreshBtn.setPrefWidth(150);

        Button viewWorkloadBtn = new Button("View Workload");
        viewWorkloadBtn.setLayoutX(330);
        viewWorkloadBtn.setLayoutY(470);
        viewWorkloadBtn.setPrefWidth(150);

        Button viewActiveDeliveriesBtn = new Button("Active Deliveries");
        viewActiveDeliveriesBtn.setLayoutX(490);
        viewActiveDeliveriesBtn.setLayoutY(470);
        viewActiveDeliveriesBtn.setPrefWidth(150);

        loadDriverAssignmentsIntoTable(tableView);
        assignBtn.setOnAction(e -> showAssignDriverDialog(tableView));
        refreshBtn.setOnAction(e -> loadDriverAssignmentsIntoTable(tableView));
        viewWorkloadBtn.setOnAction(e -> showDriverWorkloadView());
        viewActiveDeliveriesBtn.setOnAction(e -> showActiveDeliveriesView());

        pane.getChildren().addAll(tableView, assignBtn, refreshBtn, viewWorkloadBtn, viewActiveDeliveriesBtn);

        return pane;
    }

    private Pane createDepotManagementPane() {
        Pane pane = new Pane();
        pane.setPrefSize(980, 650);

        TableView<Depot> tableView = createDepotTableView();
        tableView.setLayoutX(10);
        tableView.setLayoutY(10);
        tableView.setPrefSize(960, 450);

        Button addBtn = new Button("Add Depot");
        addBtn.setLayoutX(10);
        addBtn.setLayoutY(470);
        addBtn.setPrefWidth(120);
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button editBtn = new Button("Edit Depot");
        editBtn.setLayoutX(140);
        editBtn.setLayoutY(470);
        editBtn.setPrefWidth(120);
        editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        Button deleteBtn = new Button("Delete Depot");
        deleteBtn.setLayoutX(270);
        deleteBtn.setLayoutY(470);
        deleteBtn.setPrefWidth(120);
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setLayoutX(400);
        refreshBtn.setLayoutY(470);
        refreshBtn.setPrefWidth(120);

        loadDepotsIntoTable(tableView);

        addBtn.setOnAction(e -> showAddDepotDialog(tableView));
        editBtn.setOnAction(e -> {
            Depot selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditDepotDialog(selected, tableView);
            } else {
                showAlert("No Selection", "Please select a depot to edit.", Alert.AlertType.WARNING);
            }
        });
        deleteBtn.setOnAction(e -> {
            Depot selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteDepot(selected, tableView);
            } else {
                showAlert("No Selection", "Please select a depot to delete.", Alert.AlertType.WARNING);
            }
        });
        refreshBtn.setOnAction(e -> loadDepotsIntoTable(tableView));

        pane.getChildren().addAll(tableView, addBtn, editBtn, deleteBtn, refreshBtn);

        return pane;
    }

    private TableView<Delivery> createDeliveryTableView() {
        TableView<Delivery> tableView = new TableView<>();

        TableColumn<Delivery, Integer> idCol = new TableColumn<>("Delivery ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("deliveryId"));
        idCol.setPrefWidth(80);

        TableColumn<Delivery, String> originCol = new TableColumn<>("Origin");
        originCol.setCellValueFactory(new PropertyValueFactory<>("origin"));
        originCol.setPrefWidth(120);

        TableColumn<Delivery, String> destinationCol = new TableColumn<>("Destination");
        destinationCol.setCellValueFactory(new PropertyValueFactory<>("destination"));
        destinationCol.setPrefWidth(120);

        TableColumn<Delivery, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionCol.setPrefWidth(150);

        TableColumn<Delivery, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("deliveryStatus"));
        statusCol.setPrefWidth(100);

        TableColumn<Delivery, LocalDate> dateCol = new TableColumn<>("Delivery Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("deliveryDate"));
        dateCol.setPrefWidth(100);

        TableColumn<Delivery, Integer> clientCol = new TableColumn<>("Client ID");
        clientCol.setCellValueFactory(new PropertyValueFactory<>("clientId"));
        clientCol.setPrefWidth(80);

        TableColumn<Delivery, Integer> vehicleCol = new TableColumn<>("Vehicle ID");
        vehicleCol.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        vehicleCol.setPrefWidth(80);

        tableView.getColumns().addAll(idCol, originCol, destinationCol, descriptionCol, statusCol, dateCol, clientCol, vehicleCol);

        return tableView;
    }

    private TableView<Depot> createDepotTableView() {
        TableView<Depot> tableView = new TableView<>();

        TableColumn<Depot, Integer> idCol = new TableColumn<>("Depot ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("depotId"));
        idCol.setPrefWidth(100);

        TableColumn<Depot, String> nameCol = new TableColumn<>("Depot Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("depotName"));
        nameCol.setPrefWidth(350);

        TableColumn<Depot, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(350);

        tableView.getColumns().addAll(idCol, nameCol, locationCol);

        return tableView;
    }

    private void loadDeliveriesIntoTable(TableView<Delivery> tableView, String statusFilter) {
        deliveryList.clear();
        String query;
        if (statusFilter != null && !statusFilter.isEmpty()) {
            query = "SELECT * FROM Delivery WHERE delivery_status = ? ORDER BY delivery_date DESC";
        } else {
            query = "SELECT * FROM Delivery ORDER BY delivery_date DESC";
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (statusFilter != null && !statusFilter.isEmpty()) {
                pstmt.setString(1, statusFilter);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Delivery delivery = new Delivery(
                        rs.getInt("delivery_id"),
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getString("description"),
                        rs.getString("delivery_status"),
                        rs.getDate("delivery_date") != null ? rs.getDate("delivery_date").toLocalDate() : null,
                        rs.getInt("client_id"),
                        rs.getInt("vehicle_id")
                );
                deliveryList.add(delivery);
            }

            tableView.setItems(deliveryList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load deliveries: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadDriverAssignmentsIntoTable(TableView<DriverAssignment> tableView) {
        assignmentList.clear();
        String query =
                "SELECT da.assignment_id, da.person_id, p.full_name as driver_name, " +
                        "da.delivery_id, da.role, da.hours_worked " +
                        "FROM Driver_Assignment da " +
                        "JOIN Person p ON da.person_id = p.person_id " +
                        "ORDER BY da.assignment_id DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                DriverAssignment assignment = new DriverAssignment(
                        rs.getInt("assignment_id"),
                        rs.getInt("person_id"),
                        rs.getString("driver_name"),
                        rs.getInt("delivery_id"),
                        rs.getString("role"),
                        rs.getDouble("hours_worked")
                );
                assignmentList.add(assignment);
            }

            tableView.setItems(assignmentList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load driver assignments: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadDepotsIntoTable(TableView<Depot> tableView) {
        depotList.clear();
        String query = "SELECT * FROM Depot ORDER BY depot_id";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Depot depot = new Depot(
                        rs.getInt("depot_id"),
                        rs.getString("depot_name"),
                        rs.getString("location")
                );
                depotList.add(depot);
            }

            tableView.setItems(depotList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load depots: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAssignDriverDialog(TableView<DriverAssignment> tableView) {
        Dialog<DeliveryInfo> deliveryDialog = new Dialog<>();
        deliveryDialog.setTitle("Select Delivery");
        deliveryDialog.setHeaderText("Select a delivery to assign a driver");

        ComboBox<DeliveryInfo> deliveryCombo = new ComboBox<>();
        loadActiveDeliveriesIntoCombo(deliveryCombo);

        if (deliveryCombo.getItems().isEmpty()) {
            showAlert("No Deliveries", "No active deliveries available for assignment.", Alert.AlertType.WARNING);
            return;
        }

        GridPane deliveryGrid = new GridPane();
        deliveryGrid.setHgap(10);
        deliveryGrid.setVgap(10);
        deliveryGrid.setPadding(new Insets(20));
        deliveryGrid.add(new Label("Delivery:"), 0, 0);
        deliveryGrid.add(deliveryCombo, 1, 0);

        deliveryDialog.getDialogPane().setContent(deliveryGrid);
        deliveryDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<DeliveryInfo> deliveryResult = deliveryDialog.showAndWait();
        if (deliveryResult.isPresent() && deliveryResult.get() != null) {
            int deliveryId = deliveryResult.get().getDeliveryId();

            Dialog<DriverInfo> driverDialog = new Dialog<>();
            driverDialog.setTitle("Select Driver");
            driverDialog.setHeaderText("Select a driver to assign to delivery #" + deliveryId);

            ComboBox<DriverInfo> driverCombo = new ComboBox<>();
            loadDriversIntoCombo(driverCombo);

            if (driverCombo.getItems().isEmpty()) {
                showAlert("No Drivers", "No drivers available for assignment.", Alert.AlertType.WARNING);
                return;
            }

            ComboBox<String> roleCombo = new ComboBox<>();
            roleCombo.getItems().addAll("main driver", "assistant");
            roleCombo.setValue("main driver");

            TextField hoursField = new TextField();
            hoursField.setPromptText("Hours worked (must be > 0)");

            GridPane driverGrid = new GridPane();
            driverGrid.setHgap(10);
            driverGrid.setVgap(10);
            driverGrid.setPadding(new Insets(20));
            driverGrid.add(new Label("Driver:"), 0, 0);
            driverGrid.add(driverCombo, 1, 0);
            driverGrid.add(new Label("Role:"), 0, 1);
            driverGrid.add(roleCombo, 1, 1);
            driverGrid.add(new Label("Hours Worked:"), 0, 2);
            driverGrid.add(hoursField, 1, 2);

            driverDialog.getDialogPane().setContent(driverGrid);
            driverDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Optional<DriverInfo> driverResult = driverDialog.showAndWait();
            if (driverResult.isPresent() && driverResult.get() != null) {
                try {
                    double hoursWorked = Double.parseDouble(hoursField.getText().trim());
                    if (hoursWorked <= 0) {
                        showAlert("Invalid Input", "Hours worked must be greater than 0.", Alert.AlertType.ERROR);
                        return;
                    }

                    callAssignDriverProcedure(driverResult.get().getPersonId(), deliveryId, roleCombo.getValue(), hoursWorked);
                    loadDriverAssignmentsIntoTable(tableView);
                    showAlert("Success", "Driver assigned successfully!", Alert.AlertType.INFORMATION);

                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter valid hours.", Alert.AlertType.ERROR);
                } catch (SQLException e) {
                    if (e.getMessage().contains("Duplicate")) {
                        showAlert("Error", "This driver is already assigned to this delivery.", Alert.AlertType.ERROR);
                    } else {
                        showAlert("Database Error", "Could not assign driver: " + e.getMessage(), Alert.AlertType.ERROR);
                    }
                }
            }
        }
    }

    private void loadDriversIntoCombo(ComboBox<DriverInfo> combo) {
        String query = "SELECT DISTINCT p.person_id, p.full_name " +
                "FROM Person p " +
                "WHERE EXISTS (SELECT 1 FROM FullTimeDriver ftd WHERE ftd.person_id = p.person_id) " +
                "OR EXISTS (SELECT 1 FROM ContractDriver cd WHERE cd.person_id = p.person_id) " +
                "ORDER BY p.full_name";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                combo.getItems().add(new DriverInfo(rs.getInt("person_id"), rs.getString("full_name")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load drivers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadActiveDeliveriesIntoCombo(ComboBox<DeliveryInfo> combo) {
        String query = "SELECT delivery_id, origin, destination FROM Delivery WHERE delivery_status != 'Completed' AND delivery_status != 'Cancelled' ORDER BY delivery_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                combo.getItems().add(new DeliveryInfo(
                        rs.getInt("delivery_id"),
                        "ID: " + rs.getInt("delivery_id") + " - " + rs.getString("origin") + " → " + rs.getString("destination")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load deliveries: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void callAssignDriverProcedure(int personId, int deliveryId, String role, double hoursWorked) throws SQLException {
        String call = "{CALL assign_driver_to_delivery(?, ?, ?, ?)}";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             CallableStatement cstmt = conn.prepareCall(call)) {

            cstmt.setInt(1, personId);
            cstmt.setInt(2, deliveryId);
            cstmt.setString(3, role);
            cstmt.setDouble(4, hoursWorked);
            cstmt.execute();
        }
    }

    private void showDriverWorkloadView() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Driver Workload Summary");
        dialog.setHeaderText("Driver Workload Report (Part 6b)");

        TableView<DriverWorkload> tableView = new TableView<>();
        tableView.setPrefWidth(700);
        tableView.setPrefHeight(400);

        TableColumn<DriverWorkload, Integer> personIdCol = new TableColumn<>("Driver ID");
        personIdCol.setCellValueFactory(new PropertyValueFactory<>("personId"));
        personIdCol.setPrefWidth(100);

        TableColumn<DriverWorkload, String> driverNameCol = new TableColumn<>("Driver Name");
        driverNameCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        driverNameCol.setPrefWidth(200);

        TableColumn<DriverWorkload, Integer> deliveriesCol = new TableColumn<>("# of Deliveries");
        deliveriesCol.setCellValueFactory(new PropertyValueFactory<>("numberOfDeliveries"));
        deliveriesCol.setPrefWidth(150);

        TableColumn<DriverWorkload, Double> hoursCol = new TableColumn<>("Total Hours");
        hoursCol.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        hoursCol.setPrefWidth(150);

        tableView.getColumns().addAll(personIdCol, driverNameCol, deliveriesCol, hoursCol);

        ObservableList<DriverWorkload> workloadList = FXCollections.observableArrayList();

        String query = "SELECT person_id, driver_name, number_of_deliveries, total_hours_worked FROM Driver_Workload_View ORDER BY number_of_deliveries DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                workloadList.add(new DriverWorkload(
                        rs.getInt("person_id"),
                        rs.getString("driver_name"),
                        rs.getInt("number_of_deliveries"),
                        rs.getDouble("total_hours_worked")
                ));
            }

            tableView.setItems(workloadList);

            if (workloadList.isEmpty()) {
                Label noDataLabel = new Label("No driver workload data found.");
                noDataLabel.setStyle("-fx-padding: 20;");
                dialog.getDialogPane().setContent(noDataLabel);
            } else {
                dialog.getDialogPane().setContent(tableView);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Could not load workload data: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void showActiveDeliveriesView() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Active Deliveries");
        dialog.setHeaderText("Active Deliveries Report (Part 6a)");

        TableView<ActiveDelivery> tableView = new TableView<>();
        tableView.setPrefWidth(700);
        tableView.setPrefHeight(400);

        TableColumn<ActiveDelivery, Integer> deliveryIdCol = new TableColumn<>("Delivery ID");
        deliveryIdCol.setCellValueFactory(new PropertyValueFactory<>("deliveryId"));
        deliveryIdCol.setPrefWidth(100);

        TableColumn<ActiveDelivery, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("deliveryDate"));
        dateCol.setPrefWidth(120);

        TableColumn<ActiveDelivery, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        clientCol.setPrefWidth(200);

        TableColumn<ActiveDelivery, String> vehicleCol = new TableColumn<>("Vehicle");
        vehicleCol.setCellValueFactory(new PropertyValueFactory<>("vehicleRegistration"));
        vehicleCol.setPrefWidth(150);

        TableColumn<ActiveDelivery, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("deliveryStatus"));
        statusCol.setPrefWidth(100);

        tableView.getColumns().addAll(deliveryIdCol, dateCol, clientCol, vehicleCol, statusCol);

        ObservableList<ActiveDelivery> activeList = FXCollections.observableArrayList();

        String query = "SELECT * FROM Active_Deliveries_View ORDER BY delivery_date DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                activeList.add(new ActiveDelivery(
                        rs.getInt("delivery_id"),
                        rs.getDate("delivery_date").toLocalDate(),
                        rs.getString("client_name"),
                        rs.getString("registration_number"),
                        rs.getString("delivery_status")
                ));
            }

            tableView.setItems(activeList);

            if (activeList.isEmpty()) {
                Label noDataLabel = new Label("No active deliveries found.");
                noDataLabel.setStyle("-fx-padding: 20;");
                dialog.getDialogPane().setContent(noDataLabel);
            } else {
                dialog.getDialogPane().setContent(tableView);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Could not load active deliveries: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void showUpdateStatusDialog(Delivery delivery, TableView<Delivery> tableView, String statusFilter) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Delivery Status");
        dialog.setHeaderText("Update Status for Delivery #" + delivery.getDeliveryId());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Scheduled", "In Transit", "Delivered", "Cancelled", "Delayed");
        statusCombo.setValue(delivery.getDeliveryStatus());

        grid.add(new Label("New Status:"), 0, 0);
        grid.add(statusCombo, 1, 0);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            updateDeliveryStatus(delivery.getDeliveryId(), statusCombo.getValue());
            loadDeliveriesIntoTable(tableView, statusFilter);
            showAlert("Success", "Delivery status updated successfully!", Alert.AlertType.INFORMATION);
        }
    }

    private void cancelDelivery(Delivery delivery, TableView<Delivery> tableView, String statusFilter) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Cancel Delivery");
        confirmAlert.setHeaderText("Confirm Cancellation");
        confirmAlert.setContentText("Are you sure you want to cancel delivery #" + delivery.getDeliveryId() + "?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            updateDeliveryStatus(delivery.getDeliveryId(), "Cancelled");
            loadDeliveriesIntoTable(tableView, statusFilter);
            showAlert("Success", "Delivery has been cancelled.", Alert.AlertType.INFORMATION);
        }
    }

    private void updateDeliveryStatus(int deliveryId, String status) {
        String query = "UPDATE Delivery SET delivery_status = ? WHERE delivery_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, deliveryId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not update status: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void deleteDelivery(Delivery delivery, TableView<Delivery> tableView, String statusFilter) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Delivery");
        confirmAlert.setHeaderText("Confirm Deletion");
        confirmAlert.setContentText("Are you sure you want to permanently delete delivery #" + delivery.getDeliveryId() + "?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String query = "DELETE FROM Delivery WHERE delivery_id = ?";

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, delivery.getDeliveryId());
                pstmt.executeUpdate();

                showAlert("Success", "Delivery deleted successfully!", Alert.AlertType.INFORMATION);
                loadDeliveriesIntoTable(tableView, statusFilter);

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert("Database Error", "Could not delete delivery: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAddDepotDialog(TableView<Depot> tableView) {
        Dialog<Depot> dialog = new Dialog<>();
        dialog.setTitle("Add New Depot");
        dialog.setHeaderText("Enter Depot Information");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Depot Name");

        TextField locationField = new TextField();
        locationField.setPromptText("Location");

        grid.add(new Label("Depot Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Location:"), 0, 1);
        grid.add(locationField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                return new Depot(0, nameField.getText(), locationField.getText());
            }
            return null;
        });

        Optional<Depot> result = dialog.showAndWait();
        result.ifPresent(depot -> {
            if (depot.getDepotName() != null && !depot.getDepotName().trim().isEmpty()) {
                addDepotToDatabase(depot);
                loadDepotsIntoTable(tableView);
                showAlert("Success", "Depot added successfully!", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Validation Error", "Depot name is required.", Alert.AlertType.WARNING);
            }
        });
    }

    private void showEditDepotDialog(Depot depot, TableView<Depot> tableView) {
        Dialog<Depot> dialog = new Dialog<>();
        dialog.setTitle("Edit Depot");
        dialog.setHeaderText("Edit Depot Information");

        ButtonType updateButton = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(depot.getDepotName());
        TextField locationField = new TextField(depot.getLocation());

        grid.add(new Label("Depot Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Location:"), 0, 1);
        grid.add(locationField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButton) {
                return new Depot(depot.getDepotId(), nameField.getText(), locationField.getText());
            }
            return null;
        });

        Optional<Depot> result = dialog.showAndWait();
        result.ifPresent(updatedDepot -> {
            if (updatedDepot.getDepotName() != null && !updatedDepot.getDepotName().trim().isEmpty()) {
                updateDepotInDatabase(updatedDepot);
                loadDepotsIntoTable(tableView);
                showAlert("Success", "Depot updated successfully!", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Validation Error", "Depot name is required.", Alert.AlertType.WARNING);
            }
        });
    }

    private void deleteDepot(Depot depot, TableView<Depot> tableView) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Depot");
        confirmAlert.setHeaderText("Confirm Deletion");
        confirmAlert.setContentText("Are you sure you want to delete depot '" + depot.getDepotName() + "'?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String query = "DELETE FROM Depot WHERE depot_id = ?";

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, depot.getDepotId());
                pstmt.executeUpdate();

                showAlert("Success", "Depot deleted successfully!", Alert.AlertType.INFORMATION);
                loadDepotsIntoTable(tableView);

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert("Database Error", "Could not delete depot: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAddDeliveryDialog(TableView<Delivery> tableView, String statusFilter) {
        // Create form fields
        TextField originField = new TextField();
        originField.setPromptText("Origin city/location");

        TextField destinationField = new TextField();
        destinationField.setPromptText("Destination city/location");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Delivery description");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setPrefWidth(300);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Scheduled", "In Transit", "Delivered", "Cancelled", "Delayed");
        statusCombo.setValue("Scheduled");

        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());

        TextField clientIdField = new TextField();
        clientIdField.setPromptText("Client ID (optional)");

        TextField vehicleIdField = new TextField();
        vehicleIdField.setPromptText("Vehicle ID (optional)");

        // Create dialog
        Dialog<Delivery> dialog = new Dialog<>();
        dialog.setTitle("Add New Delivery");
        dialog.setHeaderText("Enter Delivery Information");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        // Create grid and add fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Origin:"), 0, 0);
        grid.add(originField, 1, 0);
        grid.add(new Label("Destination:"), 0, 1);
        grid.add(destinationField, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descriptionArea, 1, 2);
        grid.add(new Label("Status:"), 0, 3);
        grid.add(statusCombo, 1, 3);
        grid.add(new Label("Delivery Date:"), 0, 4);
        grid.add(datePicker, 1, 4);
        grid.add(new Label("Client ID:"), 0, 5);
        grid.add(clientIdField, 1, 5);
        grid.add(new Label("Vehicle ID:"), 0, 6);
        grid.add(vehicleIdField, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                try {
                    String clientIdText = clientIdField.getText();
                    String vehicleIdText = vehicleIdField.getText();

                    Integer clientId = (clientIdText != null && !clientIdText.trim().isEmpty()) ? Integer.parseInt(clientIdText.trim()) : null;
                    Integer vehicleId = (vehicleIdText != null && !vehicleIdText.trim().isEmpty()) ? Integer.parseInt(vehicleIdText.trim()) : null;

                    return new Delivery(
                            0,
                            originField.getText(),
                            destinationField.getText(),
                            descriptionArea.getText(),
                            statusCombo.getValue(),
                            datePicker.getValue(),
                            clientId,
                            vehicleId
                    );
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Client ID and Vehicle ID must be valid numbers.", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<Delivery> deliveryResult = dialog.showAndWait();
        deliveryResult.ifPresent(delivery -> {
            if (validateDelivery(delivery)) {
                addDeliveryToDatabase(delivery);
                loadDeliveriesIntoTable(tableView, statusFilter);
            }
        });
    }

    private void addDeliveryToDatabase(Delivery delivery) {
        String query = "INSERT INTO Delivery (origin, destination, description, delivery_status, delivery_date, client_id, vehicle_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, delivery.getOrigin());
            pstmt.setString(2, delivery.getDestination());
            pstmt.setString(3, delivery.getDescription());
            pstmt.setString(4, delivery.getDeliveryStatus());
            pstmt.setDate(5, delivery.getDeliveryDate() != null ? Date.valueOf(delivery.getDeliveryDate()) : null);
            pstmt.setObject(6, delivery.getClientId(), Types.INTEGER);
            pstmt.setObject(7, delivery.getVehicleId(), Types.INTEGER);

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int deliveryId = rs.getInt(1);
                showAlert("Success", "Delivery added! ID: " + deliveryId, Alert.AlertType.INFORMATION);

                // Note: The trigger will automatically insert into delivery_log table
                // with auto-increment Log_id
            }

        } catch (SQLException e) {
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Data truncation")) {
                showAlert("Error", "Description is too long. Please shorten the description.", Alert.AlertType.ERROR);
            } else {
                showAlert("Error", "Failed to add delivery: " + errorMsg, Alert.AlertType.ERROR);
            }
        }
    }

    private void addDepotToDatabase(Depot depot) {
        String query = "INSERT INTO Depot (depot_name, location) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, depot.getDepotName());
            pstmt.setString(2, depot.getLocation());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int depotId = generatedKeys.getInt(1);
                        System.out.println("Depot added with ID: " + depotId);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not add depot: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updateDepotInDatabase(Depot depot) {
        String query = "UPDATE Depot SET depot_name = ?, location = ? WHERE depot_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, depot.getDepotName());
            pstmt.setString(2, depot.getLocation());
            pstmt.setInt(3, depot.getDepotId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not update depot: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private boolean validateDelivery(Delivery delivery) {
        if (delivery.getOrigin() == null || delivery.getOrigin().trim().isEmpty()) {
            showAlert("Validation Error", "Origin is required.", Alert.AlertType.WARNING);
            return false;
        }
        if (delivery.getDestination() == null || delivery.getDestination().trim().isEmpty()) {
            showAlert("Validation Error", "Destination is required.", Alert.AlertType.WARNING);
            return false;
        }
        if (delivery.getDeliveryStatus() == null) {
            showAlert("Validation Error", "Status is required.", Alert.AlertType.WARNING);
            return false;
        }
        if (delivery.getDeliveryDate() == null) {
            showAlert("Validation Error", "Delivery date is required.", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void setUserRole(String userRole) {
        // Role-based access can be implemented here if needed
    }

    // ==================== MODEL CLASSES ====================

    public static class Delivery {
        private final int deliveryId;
        private final String origin;
        private final String destination;
        private final String description;
        private final String deliveryStatus;
        private final LocalDate deliveryDate;
        private final Integer clientId;
        private final Integer vehicleId;

        public Delivery(int deliveryId, String origin, String destination, String description, String deliveryStatus, LocalDate deliveryDate, Integer clientId, Integer vehicleId) {
            this.deliveryId = deliveryId;
            this.origin = origin;
            this.destination = destination;
            this.description = description;
            this.deliveryStatus = deliveryStatus;
            this.deliveryDate = deliveryDate;
            this.clientId = clientId;
            this.vehicleId = vehicleId;
        }

        public int getDeliveryId() { return deliveryId; }
        public String getOrigin() { return origin; }
        public String getDestination() { return destination; }
        public String getDescription() { return description; }
        public String getDeliveryStatus() { return deliveryStatus; }
        public LocalDate getDeliveryDate() { return deliveryDate; }
        public Integer getClientId() { return clientId; }
        public Integer getVehicleId() { return vehicleId; }
    }

    public static class Depot {
        private final int depotId;
        private final String depotName;
        private final String location;

        public Depot(int depotId, String depotName, String location) {
            this.depotId = depotId;
            this.depotName = depotName;
            this.location = location;
        }

        public int getDepotId() { return depotId; }
        public String getDepotName() { return depotName; }
        public String getLocation() { return location; }
    }

    public static class DriverAssignment {
        private final int assignmentId;
        private final int personId;
        private final String driverName;
        private final int deliveryId;
        private final String role;
        private final double hoursWorked;

        public DriverAssignment(int assignmentId, int personId, String driverName, int deliveryId, String role, double hoursWorked) {
            this.assignmentId = assignmentId;
            this.personId = personId;
            this.driverName = driverName;
            this.deliveryId = deliveryId;
            this.role = role;
            this.hoursWorked = hoursWorked;
        }

        public int getAssignmentId() { return assignmentId; }
        public int getPersonId() { return personId; }
        public String getDriverName() { return driverName; }
        public int getDeliveryId() { return deliveryId; }
        public String getRole() { return role; }
        public double getHoursWorked() { return hoursWorked; }
    }

    public static class DriverWorkload {
        private final int personId;
        private final String driverName;
        private final int numberOfDeliveries;
        private final double totalHours;

        public DriverWorkload(int personId, String driverName, int numberOfDeliveries, double totalHours) {
            this.personId = personId;
            this.driverName = driverName;
            this.numberOfDeliveries = numberOfDeliveries;
            this.totalHours = totalHours;
        }

        public int getPersonId() { return personId; }
        public String getDriverName() { return driverName; }
        public int getNumberOfDeliveries() { return numberOfDeliveries; }
        public double getTotalHours() { return totalHours; }
    }

    public static class ActiveDelivery {
        private final int deliveryId;
        private final LocalDate deliveryDate;
        private final String clientName;
        private final String vehicleRegistration;
        private final String deliveryStatus;

        public ActiveDelivery(int deliveryId, LocalDate deliveryDate, String clientName, String vehicleRegistration, String deliveryStatus) {
            this.deliveryId = deliveryId;
            this.deliveryDate = deliveryDate;
            this.clientName = clientName;
            this.vehicleRegistration = vehicleRegistration;
            this.deliveryStatus = deliveryStatus;
        }

        public int getDeliveryId() { return deliveryId; }
        public LocalDate getDeliveryDate() { return deliveryDate; }
        public String getClientName() { return clientName; }
        public String getVehicleRegistration() { return vehicleRegistration; }
        public String getDeliveryStatus() { return deliveryStatus; }
    }

    public static class DriverInfo {
        private final int personId;
        private final String fullName;

        public DriverInfo(int personId, String fullName) {
            this.personId = personId;
            this.fullName = fullName;
        }

        public int getPersonId() { return personId; }
        public String getFullName() { return fullName; }

        @Override
        public String toString() { return fullName + " (ID: " + personId + ")"; }
    }

    public static class DeliveryInfo {
        private final int deliveryId;
        private final String description;

        public DeliveryInfo(int deliveryId, String description) {
            this.deliveryId = deliveryId;
            this.description = description;
        }

        public int getDeliveryId() { return deliveryId; }

        @Override
        public String toString() { return description; }
    }
}