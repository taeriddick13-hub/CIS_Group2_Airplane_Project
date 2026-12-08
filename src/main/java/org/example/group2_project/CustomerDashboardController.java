package org.example.group2_project;

import common.VO;
import DBPackage.FlightDao;
import javafx.fxml.FXML;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class CustomerDashboardController {

    private static final DateTimeFormatter DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Top bar
    @FXML
    private Label customerNameLabel;
    @FXML private Button logoutButton;

    // Search controls (7.1)
    @FXML private TextField fromCityField;
    @FXML private TextField toCityField;
    @FXML private DatePicker departureDatePicker;
    @FXML private ComboBox<String> timeFilterComboBox;
    @FXML private TextField flightNumberFilterField;
    @FXML private Button resetSearchButton;
    @FXML private Button searchFlightsButton;

    // Available flights table & booking action (7.1, 7.2, 7.6)
    @FXML private TableView<VO.Flight> availableFlightsTable;
    @FXML private TableColumn<VO.Flight, String> availFlightIdCol;
    @FXML private TableColumn<VO.Flight, String> availFromCol;
    @FXML private TableColumn<VO.Flight, String> availToCol;
    @FXML private TableColumn<VO.Flight, String> availDepartureCol;
    @FXML private TableColumn<VO.Flight, String> availArrivalCol;
    @FXML private TableColumn<VO.Flight, String> availSeatsCol;
    @FXML private Label selectedFlightSummaryLabel;
    @FXML private Button bookFlightButton;

    // Booked flights table & delete action (7.3, 7.4, 7.5)
    @FXML private Label bookedCountLabel;
    @FXML private TableView<VO.Flight> bookedFlightsTable;
    @FXML private TableColumn<VO.Flight, String> bookedFlightIdCol;
    @FXML private TableColumn<VO.Flight, String> bookedFromCol;
    @FXML private TableColumn<VO.Flight, String> bookedToCol;
    @FXML private TableColumn<VO.Flight, String> bookedDepartureCol;
    @FXML private TableColumn<VO.Flight, String> bookedArrivalCol;
    @FXML private Button deleteBookingButton;

    // Status banner (7.4, 7.5, 7.6)
    @FXML private HBox statusBanner;
    @FXML private Label statusLabel;

    private final ObservableList<VO.Flight> flightDatabase = FXCollections.observableArrayList();
    private final ObservableList<VO.Flight> filteredFlights = FXCollections.observableArrayList();
    private final ObservableList<VO.Flight> bookedFlights = FXCollections.observableArrayList();

    private VO.Customer currentCustomer;
    private final FlightDao flightDao = new FlightDao();

    @FXML
    public void initialize() {
        timeFilterComboBox.setItems(FXCollections.observableArrayList(
                "Any Time",
                "Morning (00:00 - 11:59)",
                "Afternoon (12:00 - 17:59)",
                "Evening (18:00 - 23:59)"
        ));
        timeFilterComboBox.setValue("Any Time");

        configureAvailableTable();
        configureBookedTable();

        availableFlightsTable.setItems(filteredFlights);
        bookedFlightsTable.setItems(bookedFlights);

        availableFlightsTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> updateSelectedFlightSummary(newVal));

        loadFlightDatabase();
        refreshBookedCount();
        setInfoStatus("Ready. Search flights or manage your current bookings.");
    }

    public void setCustomer(VO.Customer customer) {
        this.currentCustomer = customer;
        if (customer != null && customer.getFirstName() != null && !customer.getFirstName().isEmpty()) {
            customerNameLabel.setText("Welcome, " + customer.getFirstName());
            bookedFlights.setAll(customer.getBookedFlights());
        } else {
            customerNameLabel.setText("Welcome, Customer");
            bookedFlights.clear();
        }
        refreshBookedCount();
    }

    // 7.1 Search & Reset
    @FXML
    private void handleSearchFlights() {
        String fromQuery = safeLower(fromCityField.getText());
        String toQuery = safeLower(toCityField.getText());
        String flightNoQuery = safeLower(flightNumberFilterField.getText());
        LocalDate selectedDate = departureDatePicker.getValue();
        String timeWindow = timeFilterComboBox.getValue();

        List<VO.Flight> matches = flightDatabase.stream()
                .filter(f -> fromQuery.isEmpty() || safeLower(f.getOriginalCity()).contains(fromQuery))
                .filter(f -> toQuery.isEmpty() || safeLower(f.getDestinationCity()).contains(toQuery))
                .filter(f -> flightNoQuery.isEmpty() || safeLower(f.getFlightNumber()).contains(flightNoQuery))
                .filter(f -> selectedDate == null || f.getDepartTime().toLocalDateTime().toLocalDate().equals(selectedDate))
                .filter(f -> matchesTimeWindow(f.getDepartTime().toLocalDateTime().toLocalTime(), timeWindow))
                .collect(Collectors.toList());

        filteredFlights.setAll(matches);
        setInfoStatus("Found " + matches.size() + " matching flight(s).");
    }

    @FXML
    private void handleResetSearch() {
        fromCityField.clear();
        toCityField.clear();
        departureDatePicker.setValue(null);
        timeFilterComboBox.setValue("Any Time");
        flightNumberFilterField.clear();
        filteredFlights.setAll(flightDatabase);
        setInfoStatus("Search filters cleared. Showing all available flights.");
    }

    // 7.2, 7.4, 7.5, 7.6 Book Flight
    @FXML
    private void handleBookFlight() {
        VO.Flight selected = availableFlightsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Flight Selected", "Please select a flight from Available Flights first.");
            return;
        }

        // 7.4 Duplicate flight check
        boolean alreadyBooked = bookedFlights.stream()
                .anyMatch(f -> f.getFlightNumber().equalsIgnoreCase(selected.getFlightNumber()));
        if (alreadyBooked) {
            showWarning("Duplicate Booking",
                    "You have already booked flight " + selected.getFlightNumber() + ".");
            return;
        }

        // 7.5 Date/time conflict check
        VO.Flight conflictingFlight = bookedFlights.stream()
                .filter(selected::overlapsWith)
                .findFirst()
                .orElse(null);
        if (conflictingFlight != null) {
            showWarning("Schedule Conflict",
                    "Flight " + selected.getFlightNumber() + " (" + formatRange(selected)
                            + ") conflicts with booked flight " + conflictingFlight.getFlightNumber()
                            + " (" + formatRange(conflictingFlight) + ").");
            return;
        }

        // 7.6 Capacity check
        if (selected.isFull()) {
            showWarning("Flight Full",
                    "Flight " + selected.getFlightNumber() + " is full ("
                            + selected.getSeatsSummary() + " passengers).");
            return;
        }

        selected.setCurrentPassengers(selected.getCurrentPassengers() + 1);
        bookedFlights.add(selected);
        if (currentCustomer != null && !currentCustomer.getBookedFlights().contains(selected)) {
            currentCustomer.getBookedFlights().add(selected);
        }

        availableFlightsTable.refresh();
        refreshBookedCount();
        updateSelectedFlightSummary(selected);
        setInfoStatus("Booked flight " + selected.getFlightNumber()
                + " (" + selected.getOriginalCity() + " -> " + selected.getDestinationCity() + ").");
    }

    // 7.3 Delete / Cancel Flight
    @FXML
    private void handleDeleteBooking() {
        VO.Flight selectedBooked = bookedFlightsTable.getSelectionModel().getSelectedItem();
        if (selectedBooked == null) {
            showWarning("No Booking Selected", "Please select a booked flight to remove.");
            return;
        }

        bookedFlights.remove(selectedBooked);
        if (currentCustomer != null) {
            currentCustomer.getBookedFlights().remove(selectedBooked);
        }

        selectedBooked.setCurrentPassengers(Math.max(0, selectedBooked.getCurrentPassengers() - 1));
        availableFlightsTable.refresh();
        refreshBookedCount();
        updateSelectedFlightSummary(availableFlightsTable.getSelectionModel().getSelectedItem());
        setInfoStatus("Removed flight " + selectedBooked.getFlightNumber() + " from your account.");
    }

    @FXML
    private void handleLogout() {
        currentCustomer = null;
        bookedFlights.clear();
        setInfoStatus("Logged out.");
    }

    private void configureAvailableTable() {
        availFlightIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFlightNumber()));
        availFromCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOriginalCity()));
        availToCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestinationCity()));
        availDepartureCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDepartTime().toLocalDateTime().format(DATE_TIME_FMT)));
        availArrivalCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getArriveTime().toLocalDateTime().format(DATE_TIME_FMT)));
        availSeatsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSeatsSummary()));
    }

    private void loadFlightDatabase() {
        try {
            flightDatabase.setAll(flightDao.getAllFlights());
            filteredFlights.setAll(flightDatabase);
        } catch (Exception e) {
            setInfoStatus("Could not load flights: " + e.getMessage());
        }
    }

    private void configureBookedTable() {
        bookedFlightIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFlightNumber()));
        bookedFromCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOriginalCity()));
        bookedToCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestinationCity()));
        bookedDepartureCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDepartTime().toLocalDateTime().format(DATE_TIME_FMT)));
        bookedArrivalCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getArriveTime().toLocalDateTime().format(DATE_TIME_FMT)));
    }

    private boolean matchesTimeWindow(LocalTime time, String window) {
        if (window == null || window.startsWith("Any")) return true;
        if (window.startsWith("Morning")) return !time.isAfter(LocalTime.of(11, 59));
        if (window.startsWith("Afternoon")) {
            return !time.isBefore(LocalTime.of(12, 0)) && !time.isAfter(LocalTime.of(17, 59));
        }
        if (window.startsWith("Evening")) return !time.isBefore(LocalTime.of(18, 0));
        return true;
    }

    private void updateSelectedFlightSummary(VO.Flight flight) {
        if (flight == null) {
            selectedFlightSummaryLabel.setText("Select a flight to book");
            bookFlightButton.setDisable(false);
            return;
        }
        selectedFlightSummaryLabel.setText(
                flight.getFlightNumber() + " | " + flight.getOriginalCity() + " -> " + flight.getDestinationCity()
                        + " | Seats: " + flight.getSeatsSummary());
        bookFlightButton.setDisable(flight.isFull());
    }

    private void refreshBookedCount() {
        int count = bookedFlights.size();
        bookedCountLabel.setText(count + (count == 1 ? " flight" : " flights"));
    }

    private void showWarning(String header, String message) {
        statusBanner.setStyle("-fx-background-color: #fff3cd; -fx-border-color: #ffecb5; -fx-border-width: 1 0 0 0; -fx-padding: 10 18;");
        statusLabel.setStyle("-fx-text-fill: #664d03; -fx-font-size: 13px; -fx-font-weight: bold;");
        statusLabel.setText(message);

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Booking Blocked");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setInfoStatus(String message) {
        statusBanner.setStyle("-fx-background-color: #eef2f6; -fx-border-color: #d0d7de; -fx-border-width: 1 0 0 0; -fx-padding: 10 18;");
        statusLabel.setStyle("-fx-text-fill: #1f2328; -fx-font-size: 13px; -fx-font-weight: normal;");
        statusLabel.setText(message);
    }

    private String formatRange(VO.Flight f) {
        return f.getDepartTime().toLocalDateTime().format(DATE_TIME_FMT)
                + " - " + f.getArriveTime().toLocalDateTime().format(DATE_TIME_FMT);
    }

    private String safeLower(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
