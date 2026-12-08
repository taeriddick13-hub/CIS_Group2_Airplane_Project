package org.example.group2_project;

import DBPackage.FlightDao;
import common.Flight;
import common.VO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class FlightSearchController {

    // 1. Connect the FXML elements
    @FXML private TextField tfFromCity;
    @FXML private TextField tfToCity;
    @FXML private DatePicker dpDepartDate;

    @FXML private TableView<Flight> searchTable;
    @FXML private TableColumn<Flight, String> colFlightNum;
    @FXML private TableColumn<Flight, String> colOrigin;
    @FXML private TableColumn<Flight, String> colDestination;
    @FXML private TableColumn<Flight, Timestamp> colDepart;
    @FXML private TableColumn<Flight, Timestamp> colArrive;
    @FXML private TableColumn<Flight, Double> colPrice;
    @FXML private TableColumn<Flight, Integer> colSeatsAvailable;

    // 2. Set up the DAO and the list for the table
    private final FlightDao flightDao = new FlightDao();
    private final ObservableList<Flight> searchResults = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Bind the normal columns to the Flight object's getters
        colFlightNum.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        colOrigin.setCellValueFactory(new PropertyValueFactory<>("originalCity"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destinationCity"));
        colDepart.setCellValueFactory(new PropertyValueFactory<>("departTime"));
        colArrive.setCellValueFactory(new PropertyValueFactory<>("arriveTime"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        // ---------------------------------------------------------
        // REQ 8.6: Custom Cell Factory for Seat Availability
        // ---------------------------------------------------------
        // First, tell the column to use the getSeatsAvailable() method from Flight.java
        colSeatsAvailable.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getSeatsAvailable()).asObject()
        );

        // Next, change the text color based on how many seats are left
        colSeatsAvailable.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer seats, boolean empty) {
                super.updateItem(seats, empty);
                if (empty || seats == null) {
                    setText(null);
                    setStyle("");
                } else if (seats <= 0) {
                    setText("FULL");
                    setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                } else {
                    setText(String.valueOf(seats));
                    setStyle("-fx-text-fill: green;");
                }
            }
        });
    }

    @FXML
    private void onSearchClick() {
        String from = tfFromCity.getText().trim();
        String to = tfToCity.getText().trim();

        // Validation check
        if (from.isEmpty() || to.isEmpty() || dpDepartDate.getValue() == null) {
            showAlert("Missing Info", "Please enter From City, To City, and select a Date.");
            return;
        }

        // Convert the JavaFX DatePicker date to a SQL Date for the database
        Date sqlDate = Date.valueOf(dpDepartDate.getValue());

        try {
            // Call your DAO!
            List<VO.Flight> results = flightDao.searchFlights(from, to, sqlDate);
            searchResults.setAll((Flight) results);
            searchTable.setItems(searchResults);

            if (results.isEmpty()) {
                showAlert("No Results", "No flights found matching your criteria.");
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Could not search flights: " + e.getMessage());
        }
    }

    @FXML
    private void onBackToMainMenuClick() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) tfFromCity.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            showAlert("Error", "Could not return to main menu.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}