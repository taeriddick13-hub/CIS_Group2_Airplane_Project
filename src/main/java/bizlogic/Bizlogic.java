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

// contains the Reservable interface and service classes
// for reservations, authentication/password recovery, and flight management
public class Bizlogic {

    // The BookingResult class encapsulates the outcome of a booking operation,
    // including whether it was successful and an accompanying message for user feedback
    public static class BookingResult {
        private final boolean success;
        private final String message;

        public BookingResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    // Interface defining flight reservation operations for logged-in users
    // Interface is a class that is blueprint or contract that defines what
    // a class must do, without dictating how it does it
    public interface Reservable {
        BookingResult bookFlight(User user, Flight flight);
        boolean cancelBooking(User user, int bookingId);
        List<Booking> getUserBookings(User user);
    }

    // Enforces seat capacity, duplicate-flight prevention, schedule conflict
    // detection, and booking cancellations.
    public static class ReservationService implements Reservable {
        private final BookingDao bookingDao;
        private final FlightDao flightDao;

        public ReservationService(BookingDao bookingDao, FlightDao flightDao) {
            this.bookingDao = bookingDao;
            this.flightDao = flightDao;
        }

        @Override
        public BookingResult bookFlight(User user, Flight flight) {
            try {
                if (user == null || flight == null) {
                    return new BookingResult(false, "Invalid user or flight selection.");
                }

                // Re-query flight so seat availability is up to date (Requirement 7.6)
                Flight latestFlight = flightDao.getFlightById(flight.getFlightId());
                if (latestFlight == null) {
                    return new BookingResult(false, "Selected flight no longer exists.");
                }
                if (!latestFlight.hasAvailableSeats()) {
                    return new BookingResult(false,
                            "Flight " + latestFlight.getFlightNumber() + " is full (" +
                                    latestFlight.getBookedSeats() + "/" + latestFlight.getTotalSeats() + " seats booked).");
                }

                List<Booking> existingBookings = bookingDao.getBookingsByUserId(user.getUserId());

                for (Booking existing : existingBookings) {
                    Flight bookedFlight = existing.getFlight();

                    // Requirement 7.4: Prevent booking the same flight twice
                    if (bookedFlight.getFlightId() == latestFlight.getFlightId()) {
                        return new BookingResult(false,
                                "You have already booked flight " + latestFlight.getFlightNumber() + ".");
                    }

                    // Requirement 7.5: Warn and block overlapping flight date/time schedules
                    if (hasTimeConflict(bookedFlight, latestFlight)) {
                        return new BookingResult(false,
                                "Schedule conflict: Flight " + latestFlight.getFlightNumber() +
                                        " (" + latestFlight.getDepartureTime() + " to " + latestFlight.getArrivalTime() +
                                        ") overlaps with booked flight " + bookedFlight.getFlightNumber() +
                                        " (" + bookedFlight.getDepartureTime() + " to " + bookedFlight.getArrivalTime() + ").");
                    }
                }

                Booking newBooking = new Booking(0, user.getUserId(), latestFlight, LocalDateTime.now());
                boolean saved = bookingDao.createBooking(newBooking);

                if (!saved) {
                    return new BookingResult(false,
                            "Could not complete booking because the flight is no longer available.");
                }

                if (user instanceof Customer) {
                    ((Customer) user).setBookings(bookingDao.getBookingsByUserId(user.getUserId()));
                }

                return new BookingResult(true,
                        "Flight " + latestFlight.getFlightNumber() + " booked successfully.");
            } catch (Exception e) {
                System.err.println("Error booking flight: " + e.getMessage());
                return new BookingResult(false, "Error while booking flight: " + e.getMessage());
            }
        }

        @Override
        public boolean cancelBooking(User user, int bookingId) {
            try {
                if (user == null) {
                    return false;
                }

                List<Booking> existingBookings = bookingDao.getBookingsByUserId(user.getUserId());
                Booking target = null;
                for (Booking booking : existingBookings) {
                    if (booking.getBookingId() == bookingId) {
                        target = booking;
                        break;
                    }
                }

                if (target == null) {
                    return false;
                }

                boolean cancelled = bookingDao.cancelBooking(
                        bookingId, user.getUserId(), target.getFlight().getFlightId());

                if (cancelled && user instanceof Customer) {
                    ((Customer) user).setBookings(bookingDao.getBookingsByUserId(user.getUserId()));
                }
                return cancelled;
            } catch (Exception e) {
                System.err.println("Error cancelling booking: " + e.getMessage());
                return false;
            }
        }

        @Override
        public List<Booking> getUserBookings(User user) {
            try {
                if (user == null) {
                    return Collections.emptyList();
                }
                List<Booking> bookings = bookingDao.getBookingsByUserId(user.getUserId());
                if (user instanceof Customer) {
                    ((Customer) user).setBookings(bookings);
                }
                return bookings;
            } catch (Exception e) {
                System.err.println("Error loading bookings: " + e.getMessage());
                return Collections.emptyList();
            }
        }

        // Overlap check across [departureTime, arrivalTime] intervals
        private boolean hasTimeConflict(Flight first, Flight second) {
            return first.getDepartureTime().isBefore(second.getArrivalTime()) &&
                    second.getDepartureTime().isBefore(first.getArrivalTime());
        }
    }

    // Handles user registration, login authentication, loading saved reservations,
    // and password recovery via security question
    public static class AuthService {
        private final UserDao userDao;
        private final BookingDao bookingDao;

        public AuthService(UserDao userDao, BookingDao bookingDao) {
            this.userDao = userDao;
            this.bookingDao = bookingDao;
        }

        public boolean register(User user) {
            try {
                if (user == null || isBlank(user.getFirstName()) || isBlank(user.getLastName()) ||
                        isBlank(user.getUsername()) || isBlank(user.getPassword()) ||
                        isBlank(user.getEmail()) || isBlank(user.getSecurityQuestion()) ||
                        isBlank(user.getSecurityAnswer())) {
                    return false;
                }

                String cleanUsername = user.getUsername().trim();
                if (userDao.getSecurityQuestionByUsername(cleanUsername) != null) {
                    return false;
                }

                user.setUsername(cleanUsername);
                return userDao.registerUser(user);
            } catch (Exception e) {
                System.err.println("Error registering user: " + e.getMessage());
                return false;
            }
        }

        public User login(String username, String password) {
            try {
                if (isBlank(username) || isBlank(password)) {
                    return null;
                }

                User user = userDao.login(username.trim(), password);
                if (user instanceof Customer) {
                    List<Booking> savedBookings = bookingDao.getBookingsByUserId(user.getUserId());
                    ((Customer) user).setBookings(savedBookings);
                }
                return user;
            } catch (Exception e) {
                System.err.println("Error logging in: " + e.getMessage());
                return null;
            }
        }

        public String getSecurityQuestion(String username) {
            try {
                if (isBlank(username)) {
                    return null;
                }
                return userDao.getSecurityQuestionByUsername(username.trim());
            } catch (Exception e) {
                System.err.println("Error retrieving security question: " + e.getMessage());
                return null;
            }
        }

        public String recoverPassword(String username, String securityAnswer) {
            try {
                if (isBlank(username) || isBlank(securityAnswer)) {
                    return null;
                }
                return userDao.recoverPassword(username.trim(), securityAnswer.trim());
            } catch (Exception e) {
                System.err.println("Error recovering password: " + e.getMessage());
                return null;
            }
        }

        private boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }
    }

    // Handles flight queries for all users and flight add/update/delete actions
    // restricted to Admin accounts
    public static class FlightService {
        private final FlightDao flightDao;

        public FlightService(FlightDao flightDao) {
            this.flightDao = flightDao;
        }

        public List<Flight> searchFlights(String fromCity, String toCity, LocalDate departureDate) {
            try {
                return flightDao.searchFlights(fromCity, toCity, departureDate);
            } catch (Exception e) {
                System.err.println("Error searching flights: " + e.getMessage());
                return Collections.emptyList();
            }
        }

        public List<Flight> getAllFlights() {
            try {
                return flightDao.getAllFlights();
            } catch (Exception e) {
                System.err.println("Error listing flights: " + e.getMessage());
                return Collections.emptyList();
            }
        }

        public Flight getFlightById(int flightId) {
            try {
                return flightDao.getFlightById(flightId);
            } catch (Exception e) {
                System.err.println("Error fetching flight: " + e.getMessage());
                return null;
            }
        }

        public boolean addFlight(User currentUser, Flight flight) {
            try {
                return isAdmin(currentUser) && isValidFlight(flight) && flightDao.addFlight(flight);
            } catch (Exception e) {
                System.err.println("Error adding flight: " + e.getMessage());
                return false;
            }
        }

        public boolean updateFlight(User currentUser, Flight flight) {
            try {
                return isAdmin(currentUser) && isValidFlight(flight) && flightDao.updateFlight(flight);
            } catch (Exception e) {
                System.err.println("Error updating flight: " + e.getMessage());
                return false;
            }
        }

        public boolean deleteFlight(User currentUser, int flightId) {
            try {
                return isAdmin(currentUser) && flightDao.deleteFlight(flightId);
            } catch (Exception e) {
                System.err.println("Error deleting flight: " + e.getMessage());
                return false;
            }
        }

        private boolean isAdmin(User user) {
            return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
        }

        private boolean isValidFlight(Flight flight) {
            if (flight == null || flight.getFlightNumber() == null || flight.getFlightNumber().trim().isEmpty()) {
                return false;
            }
            if (flight.getFromCity() == null || flight.getFromCity().trim().isEmpty() ||
                    flight.getToCity() == null || flight.getToCity().trim().isEmpty()) {
                return false;
            }
            if (flight.getDepartureTime() == null || flight.getArrivalTime() == null ||
                    !flight.getArrivalTime().isAfter(flight.getDepartureTime())) {
                return false;
            }
            if (flight.getTotalSeats() <= 0 || flight.getBookedSeats() < 0 ||
                    flight.getBookedSeats() > flight.getTotalSeats()) {
                return false;
            }
            return flight.getPrice() >= 0;
        }
    }
}