package DAOPackage;

import VO.Flight;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete JDBC Data Access Object for searching and managing flights.
 */
public class FlightDao {

    // Searches flights using optional origin city, destination city, and departure date filters
    public List<Flight> searchFlights(String fromCity, String toCity, LocalDate departureDate) {
        List<Flight> flights = new ArrayList<>();
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (fromCity != null && !fromCity.trim().isEmpty()) {
            conditions.add("LOWER(from_city) LIKE LOWER(?)");
            params.add("%" + fromCity.trim() + "%");
        }
        if (toCity != null && !toCity.trim().isEmpty()) {
            conditions.add("LOWER(to_city) LIKE LOWER(?)");
            params.add("%" + toCity.trim() + "%");
        }
        if (departureDate != null) {
            conditions.add("departure_time >= ? AND departure_time < ?");
            params.add(Timestamp.valueOf(departureDate.atStartOfDay()));
            params.add(Timestamp.valueOf(departureDate.plusDays(1).atStartOfDay()));
        }

        String sql = "SELECT * FROM flights" +
                (conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions)) +
                " ORDER BY departure_time ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapRowToFlight(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching flights: " + e.getMessage());
        }
        return flights;
    }

    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_time ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                flights.add(mapRowToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listing flights: " + e.getMessage());
        }
        return flights;
    }

    public Flight getFlightById(int flightId) {
        String sql = "SELECT * FROM flights WHERE flight_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, flightId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToFlight(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving flight: " + e.getMessage());
        }
        return null;
    }

    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, from_city, to_city, " +
                "departure_time, arrival_time, total_seats, booked_seats, price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, flight.getFlightNumber());
            pstmt.setString(2, flight.getFromCity());
            pstmt.setString(3, flight.getToCity());
            pstmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            pstmt.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            pstmt.setInt(6, flight.getTotalSeats());
            pstmt.setInt(7, flight.getBookedSeats());
            pstmt.setDouble(8, flight.getPrice());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        flight.setFlightId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding flight: " + e.getMessage());
        }
        return false;
    }

    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET flight_number = ?, from_city = ?, to_city = ?, " +
                "departure_time = ?, arrival_time = ?, total_seats = ?, booked_seats = ?, price = ? " +
                "WHERE flight_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flight.getFlightNumber());
            pstmt.setString(2, flight.getFromCity());
            pstmt.setString(3, flight.getToCity());
            pstmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            pstmt.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            pstmt.setInt(6, flight.getTotalSeats());
            pstmt.setInt(7, flight.getBookedSeats());
            pstmt.setDouble(8, flight.getPrice());
            pstmt.setInt(9, flight.getFlightId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating flight: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteFlight(int flightId) {
        String sql = "DELETE FROM flights WHERE flight_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, flightId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting flight: " + e.getMessage());
        }
        return false;
    }

    private Flight mapRowToFlight(ResultSet rs) throws SQLException {
        Flight flight = new Flight();
        flight.setFlightId(rs.getInt("flight_id"));
        flight.setFlightNumber(rs.getString("flight_number"));
        flight.setFromCity(rs.getString("from_city"));
        flight.setToCity(rs.getString("to_city"));
        flight.setDepartureTime(rs.getTimestamp("departure_time").toLocalDateTime());
        flight.setArrivalTime(rs.getTimestamp("arrival_time").toLocalDateTime());
        flight.setTotalSeats(rs.getInt("total_seats"));
        flight.setBookedSeats(rs.getInt("booked_seats"));
        flight.setPrice(rs.getDouble("price"));
        return flight;
    }
}