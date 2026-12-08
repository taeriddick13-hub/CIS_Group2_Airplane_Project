package org.example.group2_project;

import DBPackage.FlightDao;
import common.CustomExceptions;
import common.Flight;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class AdminController {

    // 1. Declare the UI elements using the fx:id from your FXML
    @FXML private TableView<Flight> flightTable;
    @FXML private TableColumn<Flight, Integer> colFlightId;
    @FXML private TableColumn<Flight, String> colFlightNumber;
    @FXML private TableColumn<Flight, String> colOrigin;
    @FXML private TableColumn<Flight, String> colDestination;
    @FXML private TableColumn<Flight, Timestamp> colDepartTime;
    @FXML private TableColumn<Flight, Timestamp> colArriveTime;
    @FXML private TableColumn<Flight, Integer> colMaxCapacity;
    @FXML private TableColumn<Flight, Integer> colCurrentPassengers;
    @FXML private TableColumn<Flight, Double> colPrice;

    @FXML private TextField tfFlightId;
    @FXML private TextField tfFlightNumber;
    @FXML private TextField tfOrigin;
    @FXML private TextField tfDestination;
    @FXML private TextField tfDepartTime;
    @FXML private TextField tfArriveTime;
    @FXML private TextField tfMaxCapacity;
    @FXML private TextField tfCurrentPassengers;
    @FXML private TextField tfPrice;

    @FXML private Button btnAdd;

    // 2. Create the DAO and the list that feeds the table
    private final FlightDao flightDao = new FlightDao();
    private final ObservableList<Flight> flightList = FXCollections.observableArrayList();

    // 3. The initialize() method runs automatically when the screen loads
    @FXML
    public void initialize() {
        // Connect the Table Columns to the Flight object getters
        colFlightId.setCellValueFactory(new PropertyValueFactory<>("flightID"));
        colFlightNumber.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colOrigin.setCellValueFactory(new PropertyValueFactory<>("originalCity"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destinationCity"));
        colDepartTime.setCellValueFactory(new PropertyValueFactory<>("departTime"));
        colArriveTime.setCellValueFactory(new PropertyValueFactory<>("arriveTime"));
        colMaxCapacity.setCellValueFactory(new PropertyValueFactory<>("maxCapacity"));
        colCurrentPassengers.setCellValueFactory(new PropertyValueFactory<>("currentPassengers"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        // When a user clicks a row in the table, fill the text fields
        flightTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selectedFlight) -> {
                    if (selectedFlight != null) {
                        populateFormFields(selectedFlight);
                    }
                }
        );

        // Load the data into the table
        loadFlightData();
    }

    // --- Button Actions ---
    // NOTE: Make sure to add onAction="#onAddClick", etc., to your FXML buttons!

    @FXML
    private void onAddClick() {
        try {
            Flight newFlight = getFlightFromForm(false);
            flightDao.addNewFlight(newFlight);
            loadFlightData(); // Refresh table
            clearForm();
            showAlert("Success", "Flight added successfully.");
        } catch (Exception e) {
            showAlert("Error", "Could not add flight: " + e.getMessage());
        }
    }

    @FXML
    private void onBackToMainMenuClick() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());
            javafx.stage.Stage stage = (javafx.stage.Stage) btnAdd.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            showAlert("Error", "Could not return to main menu.");
        }
    }

    @FXML
    private void onUpdateClick() {
        try {
            int flightId = Integer.parseInt(tfFlightId.getText().trim());
            Flight updatedFlight = getFlightFromForm(true);
            flightDao.updateFlight(flightId, updatedFlight);
            loadFlightData(); // Refresh table
            clearForm();
            showAlert("Success", "Flight updated successfully.");
        } catch (NumberFormatException e) {
            showAlert("Error", "Please select a valid flight ID.");
        } catch (CustomExceptions.FlightNotFoundException e) {
            showAlert("Not Found", e.getMessage());
        } catch (Exception e) {
            showAlert("Error", "Could not update flight: " + e.getMessage());
        }
    }

    @FXML
    private void onDeleteClick() {
        try {
            int flightId = Integer.parseInt(tfFlightId.getText().trim());

            // Confirmation dialog before deleting
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete flight " + flightId + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.YES) {
                flightDao.deleteFlight(flightId);
                loadFlightData(); // Refresh table
                clearForm();
                showAlert("Success", "Flight deleted.");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please select a flight to delete.");
        } catch (CustomExceptions.FlightNotFoundException e) {
            showAlert("Not Found", e.getMessage());
        } catch (Exception e) {
            showAlert("Error", "Could not delete flight: " + e.getMessage());
        }
    }

    // --- Helper Methods ---

    private void loadFlightData() {
        try {
            List<Flight> flights = flightDao.getAllFlights();
            flightList.setAll(flights);
            flightTable.setItems(flightList);
        } catch (SQLException e) {
            showAlert("Database Error", "Could not load flights: " + e.getMessage());
        }
    }

    // Grabs text from the form and turns it into a Flight object
    private Flight getFlightFromForm(boolean includeId) {
        int id = includeId ? Integer.parseInt(tfFlightId.getText().trim()) : 0;
        String num = tfFlightNumber.getText().trim();
        String origin = tfOrigin.getText().trim();
        String dest = tfDestination.getText().trim();

        // Convert String from textfield to Timestamp (Requires format: yyyy-mm-dd hh:mm:ss)
        Timestamp depart = Timestamp.valueOf(tfDepartTime.getText().trim());
        Timestamp arrive = Timestamp.valueOf(tfArriveTime.getText().trim());

        int maxCap = Integer.parseInt(tfMaxCapacity.getText().trim());
        int currentPass = tfCurrentPassengers.getText().isEmpty() ? 0 : Integer.parseInt(tfCurrentPassengers.getText().trim());
        double price = Double.parseDouble(tfPrice.getText().trim());

        if (num.isEmpty() || origin.isEmpty() || dest.isEmpty()) {
            throw new IllegalArgumentException("Flight number and cities are required.");
        }
        if (maxCap <= 0) {
            throw new IllegalArgumentException("Maximum capacity must be greater than zero.");
        }
        if (currentPass < 0 || currentPass > maxCap) {
            throw new IllegalArgumentException("Current passengers must be between zero and maximum capacity.");
        }
        if (!arrive.after(depart)) {
            throw new IllegalArgumentException("Arrival time must be after departure time.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }

        return new Flight(id, num, origin, dest, depart, arrive, maxCap, currentPass, price);
    }

    // Fills the text fields when a table row is clicked
    private void populateFormFields(Flight flight) {
        tfFlightId.setText(String.valueOf(flight.getFlightID()));
        tfFlightNumber.setText(flight.getFlightNumber());
        tfOrigin.setText(flight.getOriginalCity());
        tfDestination.setText(flight.getDestinationCity());

        // Timestamp.toString() automatically formats it correctly for the text field
        tfDepartTime.setText(flight.getDepartTime().toString());
        tfArriveTime.setText(flight.getArriveTime().toString());

        tfMaxCapacity.setText(String.valueOf(flight.getMaxCapacity()));
        tfCurrentPassengers.setText(String.valueOf(flight.getCurrentPassengers()));
        tfPrice.setText(String.valueOf(flight.getPrice()));
    }

    private void clearForm() {
        tfFlightId.clear();
        tfFlightNumber.clear();
        tfOrigin.clear();
        tfDestination.clear();
        tfDepartTime.clear();
        tfArriveTime.clear();
        tfMaxCapacity.clear();
        tfCurrentPassengers.clear();
        tfPrice.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}