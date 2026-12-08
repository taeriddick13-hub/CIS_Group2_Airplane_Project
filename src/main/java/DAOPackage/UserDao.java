package DAOPackage;

import VO.Admin;
import VO.Customer;
import VO.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// for registering, logging in, and recovering passwords for users
public class UserDao {

    // Registers a Customer or Admin account and populates the generated userId
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (first_name, last_name, address, zip, state, " +
                "username, password, email, ssn, security_question, security_answer, role, employee_code) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getFirstName());
            pstmt.setString(2, user.getLastName());
            pstmt.setString(3, user.getAddress());
            pstmt.setString(4, user.getZip());
            pstmt.setString(5, user.getState());
            pstmt.setString(6, user.getUsername());
            pstmt.setString(7, user.getPassword());
            pstmt.setString(8, user.getEmail());
            pstmt.setString(9, user.getSsn());
            pstmt.setString(10, user.getSecurityQuestion());
            pstmt.setString(11, user.getSecurityAnswer());
            pstmt.setString(12, user.getRole());

            if (user instanceof Admin) {
                pstmt.setString(13, ((Admin) user).getEmployeeCode());
            } else {
                pstmt.setString(13, null);
            }

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setUserId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
        }
        return false;
    }

    // Authenticates credentials and returns a concrete Customer or Admin instance
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during login: " + e.getMessage());
        }
        return null;
    }

    // Retrieves the registered security question for a username (Requirement 6)
    public String getSecurityQuestionByUsername(String username) {
        String sql = "SELECT security_question FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("security_question");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving security question: " + e.getMessage());
        }
        return null;
    }

    // Verifies the security answer and returns the stored password on match
    public String recoverPassword(String username, String securityAnswer) {
        String sql = "SELECT password, security_answer FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedAnswer = rs.getString("security_answer");
                    if (storedAnswer != null && securityAnswer != null
                            && storedAnswer.equalsIgnoreCase(securityAnswer.trim())) {
                        return rs.getString("password");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error recovering password: " + e.getMessage());
        }
        return null;
    }

    // Converts a database row into an Admin or Customer object
    private User mapRowToUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        int userId = rs.getInt("user_id");
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        String address = rs.getString("address");
        String zip = rs.getString("zip");
        String state = rs.getString("state");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String email = rs.getString("email");
        String ssn = rs.getString("ssn");
        String question = rs.getString("security_question");
        String answer = rs.getString("security_answer");

        if ("ADMIN".equalsIgnoreCase(role)) {
            return new Admin(userId, firstName, lastName, address, zip, state,
                    username, password, email, ssn, question, answer,
                    rs.getString("employee_code"));
        }
        return new Customer(userId, firstName, lastName, address, zip, state,
                username, password, email, ssn, question, answer);
    }
}