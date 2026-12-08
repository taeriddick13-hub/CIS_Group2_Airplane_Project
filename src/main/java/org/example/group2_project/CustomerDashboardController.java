package org.example.group2_project;

import VO.Booking;
import VO.Customer;
import VO.Flight;
import bizlogic.Bizlogic;
import bizlogic.Facade;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.io.IOException;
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
import javafx.stage.Stage;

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
    @FXML private TableView<Flight> availableFlightsTable;
    @FXML private TableColumn<Flight, String> availFlightIdCol;
    @FXML private TableColumn<Flight, String> availFromCol;
    @FXML private TableColumn<Flight, String> availToCol;
    @FXML private TableColumn<Flight, String> availDepartureCol;
    @FXML private TableColumn<Flight, String> availArrivalCol;
    @FXML private TableColumn<Flight, String> availSeatsCol;
    @FXML private Label selectedFlightSummaryLabel;
    @FXML private Button bookFlightButton;

    // Booked flights table & delete action (7.3, 7.4, 7.5)
    @FXML private Label bookedCountLabel;
    @FXML private TableView<Flight> bookedFlightsTable;
    @FXML private TableColumn<Flight, String> bookedFlightIdCol;
    @FXML private TableColumn<Flight, String> bookedFromCol;
    @FXML private TableColumn<Flight, String> bookedToCol;
    @FXML private TableColumn<Flight, String> bookedDepartureCol;
    @FXML private TableColumn<Flight, String> bookedArrivalCol;
    @FXML private Button deleteBookingButton;

    // Status banner (7.4, 7.5, 7.6)
    @FXML private HBox statusBanner;
    @FXML private Label statusLabel;

    private final ObservableList<Flight> flightDatabase = FXCollections.observableArrayList();
    private final ObservableList<Flight> filteredFlights = FXCollections.observableArrayList();
    private final ObservableList<Flight> bookedFlights = FXCollections.observableArrayList();

    private Customer currentCustomer;
    private final Facade facade = new Facade();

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

    public void setCustomer(Customer customer) {
        this.currentCustomer = customer;
        facade.setCurrentUser(customer);
        if (customer != null && customer.getFirstName() != null && !customer.getFirstName().isEmpty()) {
            customerNameLabel.setText("Welcome, " + customer.getFirstName());
            refreshBookedFlights();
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

        List<Flight> matches = flightDatabase.stream()
                .filter(f -> fromQuery.isEmpty() || safeLower(f.getFromCity()).contains(fromQuery))
                .filter(f -> toQuery.isEmpty() || safeLower(f.getToCity()).contains(toQuery))
                .filter(f -> flightNoQuery.isEmpty() || safeLower(f.getFlightNumber()).contains(flightNoQuery))
                .filter(f -> selectedDate == null || f.getDepartureTime().toLocalDate().equals(selectedDate))
                .filter(f -> matchesTimeWindow(f.getDepartureTime().toLocalTime(), timeWindow))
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
        Flight selected = availableFlightsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Flight Selected", "Please select a flight from Available Flights first.");
            return;
        }
        Bizlogic.BookingResult result = facade.bookFlightById(selected.getFlightId());
        if (!result.isSuccess()) {
            showWarning("Booking Blocked", result.getMessage());
            return;
        }

        loadFlightDatabase();
        refreshBookedFlights();
        setInfoStatus(result.getMessage());
    }

    // 7.3 Delete / Cancel Flight
    @FXML
    private void handleDeleteBooking() {
        Flight selectedBooked = bookedFlightsTable.getSelectionModel().getSelectedItem();
        if (selectedBooked == null) {
            showWarning("No Booking Selected", "Please select a booked flight to remove.");
            return;
        }
        int bookingId = findBookingId(selectedBooked);
        if (bookingId == 0) {
            showWarning("No Booking Found", "Could not find the selected reservation.");
            return;
        }
        if (!facade.cancelBooking(bookingId)) {
            showWarning("Cancellation Failed", "Could not remove the selected reservation.");
            return;
        }

        loadFlightDatabase();
        refreshBookedFlights();
        setInfoStatus("Removed flight " + selectedBooked.getFlightNumber() + " from your account.");
    }

    @FXML
    private void handleLogout() {
        facade.logout();
        currentCustomer = null;
        bookedFlights.clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setTitle("Log In");
            stage.setScene(scene);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Logout Failed");
            alert.setHeaderText("Unable to return to the login screen.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private void configureAvailableTable() {
        availFlightIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFlightNumber()));
        availFromCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFromCity()));
        availToCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getToCity()));
        availDepartureCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDepartureTime().format(DATE_TIME_FMT)));
        availArrivalCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getArrivalTime().format(DATE_TIME_FMT)));
        availSeatsCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getBookedSeats() + " / " + c.getValue().getTotalSeats()));
    }

    private void loadFlightDatabase() {
        flightDatabase.setAll(facade.getAllFlights());
        filteredFlights.setAll(flightDatabase);
    }

    private void configureBookedTable() {
        bookedFlightIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFlightNumber()));
        bookedFromCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFromCity()));
        bookedToCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getToCity()));
        bookedDepartureCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDepartureTime().format(DATE_TIME_FMT)));
        bookedArrivalCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getArrivalTime().format(DATE_TIME_FMT)));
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

    private void updateSelectedFlightSummary(Flight flight) {
        if (flight == null) {
            selectedFlightSummaryLabel.setText("Select a flight to book");
            bookFlightButton.setDisable(false);
            return;
        }
        selectedFlightSummaryLabel.setText(
                flight.getFlightNumber() + " | " + flight.getFromCity() + " -> " + flight.getToCity()
                        + " | Seats: " + flight.getBookedSeats() + " / " + flight.getTotalSeats());
        bookFlightButton.setDisable(!flight.hasAvailableSeats());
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

    private String formatRange(Flight flight) {
        return flight.getDepartureTime().format(DATE_TIME_FMT)
                + " - " + flight.getArrivalTime().format(DATE_TIME_FMT);
    }

    private void refreshBookedFlights() {
        List<Flight> reservations = facade.getMyBookings().stream()
                .map(Booking::getFlight)
                .toList();
        bookedFlights.setAll(reservations);
        refreshBookedCount();
    }

    private int findBookingId(Flight selectedFlight) {
        for (Booking booking : facade.getMyBookings()) {
            if (booking.getFlight().getFlightId() == selectedFlight.getFlightId()) {
                return booking.getBookingId();
            }
        }
        return 0;
    }

    private String safeLower(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
