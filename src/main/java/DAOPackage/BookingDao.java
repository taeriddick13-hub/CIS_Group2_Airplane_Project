package DAOPackage;

import VO.Booking;
import VO.Flight;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for creating, cancelling, and loading flight bookings.
 */
public class BookingDao {

    // Creates a booking and increments booked_seats atomically inside a transaction
    public boolean createBooking(Booking booking) {
        String insertSql = "INSERT INTO bookings (my_row_id, flight_id, booked_at) VALUES (?, ?, ?)";
        String incrementSeatSql = "UPDATE flights SET booked_seats = booked_seats + 1 " +
                "WHERE flight_id = ? AND booked_seats < total_seats";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Prevent overbooking at the database level (Requirement 7.6)
            try (PreparedStatement seatStmt = conn.prepareStatement(incrementSeatSql)) {
                seatStmt.setInt(1, booking.getFlight().getFlightId());
                if (seatStmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setInt(1, booking.getUserId());
                insertStmt.setInt(2, booking.getFlight().getFlightId());
                insertStmt.setTimestamp(3, Timestamp.valueOf(booking.getBookedAt()));
                insertStmt.executeUpdate();

                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        booking.setBookingId(keys.getInt(1));
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error creating booking: " + e.getMessage());
            rollbackQuietly(conn);
        } finally {
            resetAndClose(conn);
        }
        return false;
    }

    // Deletes a booking from the user's account and frees a seat on the flight
    public boolean cancelBooking(int bookingId, int userId, int flightId) {
        String deleteSql = "DELETE FROM bookings WHERE booking_id = ? AND my_row_id = ?";
        String decrementSeatSql = "UPDATE flights SET booked_seats = booked_seats - 1 " +
                "WHERE flight_id = ? AND booked_seats > 0";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, bookingId);
                deleteStmt.setInt(2, userId);
                if (deleteStmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement seatStmt = conn.prepareStatement(decrementSeatSql)) {
                seatStmt.setInt(1, flightId);
                seatStmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error cancelling booking: " + e.getMessage());
            rollbackQuietly(conn);
        } finally {
            resetAndClose(conn);
        }
        return false;
    }

    // Loads all reservations and flight details for a user after login (Requirement 10)
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.booking_id, b.my_row_id, b.booked_at, " +
                "f.flight_id, f.flight_number, f.from_city, f.to_city, " +
                "f.departure_time, f.arrival_time, f.total_seats, f.booked_seats, f.price " +
                "FROM bookings b " +
                "JOIN flights f ON b.flight_id = f.flight_id " +
                "WHERE b.my_row_id = ? " +
                "ORDER BY f.departure_time ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Flight flight = new Flight(
                            rs.getInt("flight_id"),
                            rs.getString("flight_number"),
                            rs.getString("from_city"),
                            rs.getString("to_city"),
                            rs.getTimestamp("departure_time").toLocalDateTime(),
                            rs.getTimestamp("arrival_time").toLocalDateTime(),
                            rs.getInt("total_seats"),
                            rs.getInt("booked_seats"),
                            rs.getDouble("price")
                    );

                    LocalDateTime bookedAt = rs.getTimestamp("booked_at").toLocalDateTime();
                    bookings.add(new Booking(
                            rs.getInt("booking_id"),
                            rs.getInt("my_row_id"),
                            flight,
                            bookedAt
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading bookings for user: " + e.getMessage());
        }
        return bookings;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Rollback error: " + ex.getMessage());
            }
        }
    }

    private void resetAndClose(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ex) {
                System.err.println("Connection close error: " + ex.getMessage());
            }
        }
    }
}
