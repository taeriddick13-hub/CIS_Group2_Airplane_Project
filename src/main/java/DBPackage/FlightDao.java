package DBPackage;

import common.Flight;
import common.CustomExceptions.FlightFullyBookedException;
import common.CustomExceptions.FlightNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightDao {

    // 1. Get all flights (for the Admin Panel)
    public List<Flight> getAllFlights() throws SQLException {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        }
        return flights;
    }

    // 2. Search flights (for the Customer Search View)
    public List<Flight> searchFlights(String fromCity, String toCity, Date date) throws SQLException {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE LOWER(original_city) = LOWER(?) AND LOWER(destination_city) = LOWER(?) AND DATE(depart_time) = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fromCity);
            stmt.setString(2, toCity);
            stmt.setDate(3, date);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSetToFlight(rs));
                }
            }
        }
        return flights;
    }

    // 3. Add a new flight (Admin)
    public void addNewFlight(Flight flight) throws SQLException {
        String sql = "INSERT INTO flights (flight_number, original_city, destination_city, depart_time, arrive_time, max_capacity, current_passengers, price) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getOriginalCity());
            stmt.setString(3, flight.getDestinationCity());
            stmt.setTimestamp(4, flight.getDepartTime());
            stmt.setTimestamp(5, flight.getArriveTime());
            stmt.setInt(6, flight.getMaxCapacity());
            stmt.setInt(7, 0); // New flights always start with 0 passengers
            stmt.setDouble(8, flight.getPrice());

            stmt.executeUpdate();
        }
    }

    // 4. Update an existing flight (Admin)
    public void updateFlight(int flightId, Flight flight) throws SQLException, FlightNotFoundException {
        if (!flightExists(flightId)) {
            throw new FlightNotFoundException("Flight with ID " + flightId + " does not exist.");
        }

        String sql = "UPDATE flights SET flight_number=?, original_city=?, destination_city=?, depart_time=?, arrive_time=?, max_capacity=?, current_passengers=?, price=? WHERE flight_id=?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getOriginalCity());
            stmt.setString(3, flight.getDestinationCity());
            stmt.setTimestamp(4, flight.getDepartTime());
            stmt.setTimestamp(5, flight.getArriveTime());
            stmt.setInt(6, flight.getMaxCapacity());
            stmt.setInt(7, flight.getCurrentPassengers());
            stmt.setDouble(8, flight.getPrice());
            stmt.setInt(9, flightId);

            stmt.executeUpdate();
        }
    }

    // 5. Delete a flight (Admin)
    public void deleteFlight(int flightId) throws SQLException, FlightNotFoundException {
        if (!flightExists(flightId)) {
            throw new FlightNotFoundException("Flight with ID " + flightId + " does not exist.");
        }

        String sql = "DELETE FROM flights WHERE flight_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, flightId);
            stmt.executeUpdate();
        }
    }

    // 6. Validate Capacity (Crucial for Team Member 3)
    public void validateFlightCapacity(int flightId) throws SQLException, FlightNotFoundException, FlightFullyBookedException {
        String sql = "SELECT max_capacity, current_passengers FROM flights WHERE flight_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, flightId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int maxCap = rs.getInt("max_capacity");
                    int currentPass = rs.getInt("current_passengers");

                    if (currentPass >= maxCap) {
                        throw new FlightFullyBookedException("Flight is fully booked.");
                    }
                } else {
                    throw new FlightNotFoundException("Flight ID " + flightId + " not found.");
                }
            }
        }
    }

    // --- Helper Methods ---

    private boolean flightExists(int flightId) throws SQLException {
        String sql = "SELECT 1 FROM flights WHERE flight_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Flight mapResultSetToFlight(ResultSet rs) throws SQLException {
        return new Flight(
                rs.getInt("flight_id"),
                rs.getString("flight_number"),
                rs.getString("original_city"),
                rs.getString("destination_city"),
                rs.getTimestamp("depart_time"),
                rs.getTimestamp("arrive_time"),
                rs.getInt("max_capacity"),
                rs.getInt("current_passengers"),
                rs.getDouble("price")
        );
    }
}