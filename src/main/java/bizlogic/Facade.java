package bizlogic;

import DAOPackage.BookingDao;
import DAOPackage.FlightDao;
import DAOPackage.UserDao;
import VO.Booking;
import VO.Customer;
import VO.Flight;
import VO.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Facade simplifying authentication, flight search, reservations, and admin
 * flight operations for JavaFX controllers.
 */
public class Facade {
    private final Bizlogic.AuthService authService;
    private final Bizlogic.FlightService flightService;
    private final Bizlogic.Reservable reservationService;
    private User currentUser;

    public Facade() {
        UserDao userDao = new UserDao();
        FlightDao flightDao = new FlightDao();
        BookingDao bookingDao = new BookingDao();

        this.authService = new Bizlogic.AuthService(userDao, bookingDao);
        this.flightService = new Bizlogic.FlightService(flightDao);
        this.reservationService = new Bizlogic.ReservationService(bookingDao, flightDao);
    }

    // --- Authentication, Registration & Recovery ---

    public boolean registerCustomer(String firstName, String lastName, String address,
                                    String zip, String state, String username,
                                    String password, String email, String ssn,
                                    String securityQuestion, String securityAnswer) {
        Customer customer = new Customer(
                0, firstName, lastName, address, zip, state,
                username, password, email, ssn, securityQuestion, securityAnswer
        );
        return authService.register(customer);
    }

    public boolean login(String username, String password) {
        User loggedIn = authService.login(username, password);
        if (loggedIn != null) {
            this.currentUser = loggedIn;
            return true;
        }
        return false;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public String getSecurityQuestion(String username) {
        return authService.getSecurityQuestion(username);
    }

    public String recoverPassword(String username, String securityAnswer) {
        return authService.recoverPassword(username, securityAnswer);
    }

    // --- Flight Search & Reservations ---

    public List<Flight> searchFlights(String fromCity, String toCity, LocalDate departureDate) {
        return flightService.searchFlights(fromCity, toCity, departureDate);
    }

    public List<Flight> getAllFlights() {
        return flightService.getAllFlights();
    }

    public Bizlogic.BookingResult bookFlightById(int flightId) {
        if (currentUser == null) {
            return new Bizlogic.BookingResult(false, "Please log in before booking a flight.");
        }
        Flight flight = flightService.getFlightById(flightId);
        return reservationService.bookFlight(currentUser, flight);
    }

    public boolean cancelBooking(int bookingId) {
        if (currentUser == null) {
            return false;
        }
        return reservationService.cancelBooking(currentUser, bookingId);
    }

    public List<Booking> getMyBookings() {
        if (currentUser == null) {
            return Collections.emptyList();
        }
        return reservationService.getUserBookings(currentUser);
    }

    // --- Admin Flight Management ---

    public boolean addFlight(String flightNumber, String fromCity, String toCity,
                             LocalDateTime departureTime, LocalDateTime arrivalTime,
                             int totalSeats, double price) {
        Flight flight = new Flight(
                0, flightNumber, fromCity, toCity,
                departureTime, arrivalTime, totalSeats, 0, price
        );
        return flightService.addFlight(currentUser, flight);
    }

    public boolean updateFlight(Flight flight) {
        return flightService.updateFlight(currentUser, flight);
    }

    public boolean deleteFlight(int flightId) {
        return flightService.deleteFlight(currentUser, flightId);
    }
}