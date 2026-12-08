package DBPackage;

import common.VO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class DBUtil {
    public static final String DB_URL =
            System.getenv().getOrDefault("DB_URL",
                    "jdbc:mysql://localhost:3306/airline"
                            + "?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    public static final String DB_USER =
            System.getenv().getOrDefault("DB_USER", "");
    public static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        if (DB_USER.isBlank() || DB_PASSWORD.isBlank()) {
            throw new SQLException("Database credentials are not configured. Set DB_URL, DB_USER, and DB_PASSWORD.");
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public VO.User login(VO vo) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vo.getUsername());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                if (!verifyPassword(vo.getPassword(), rs.getString("password"))) {
                    return null;
                }

                VO outer = new VO();
                String role = rs.getString("role");
                int id = rs.getInt("user_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String address = rs.getString("address");
                String zip = rs.getString("zip");
                String state = rs.getString("state");
                String email = rs.getString("email");
                String ssn = rs.getString("ssn");
                String question = rs.getString("security_question");
                String answer = rs.getString("security_answer");

                if ("ADMIN".equalsIgnoreCase(role)) {
                    return outer.new Admin(id, firstName, lastName, address, zip, state,
                            vo.getUsername(), vo.getPassword(), email, ssn, question, answer);
                }
                return outer.new Customer(id, firstName, lastName, address, zip, state,
                        vo.getUsername(), vo.getPassword(), email, ssn, question, answer);
            }
        }
    }

    public String getSecurityQuestion(String username) throws SQLException {
        String sql = "SELECT security_question FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("security_question") : null;
            }
        }
    }

    public VO.Customer recoverCustomer(String username, String answer) throws SQLException {
        String sql = "SELECT user_id, first_name, last_name, address, zip, state, email, ssn, "
                + "security_question, security_answer, role FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()
                        || !"CUSTOMER".equalsIgnoreCase(rs.getString("role"))
                        || !equalsAnswer(answer, rs.getString("security_answer"))) {
                    return null;
                }

                VO userData = new VO();
                return userData.new Customer(
                        rs.getInt("user_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("address"),
                        rs.getString("zip"),
                        rs.getString("state"),
                        username,
                        null,
                        rs.getString("email"),
                        rs.getString("ssn"),
                        rs.getString("security_question"),
                        rs.getString("security_answer"));
            }
        }
    }

    private static boolean equalsAnswer(String supplied, String stored) {
        return supplied != null && stored != null
                && supplied.trim().equalsIgnoreCase(stored.trim());
    }

    public void register(VO vo) throws SQLException {
        String sql = "INSERT INTO users "
                + "(username, password, email, first_name, last_name, address, zip, state, "
                + "security_question, security_answer, role) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CUSTOMER')";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vo.getUsername());
            stmt.setString(2, hashPassword(vo.getPassword()));
            stmt.setString(3, vo.getEmail());
            stmt.setString(4, vo.getFirst_name());
            stmt.setString(5, vo.getLast_name());
            stmt.setString(6, vo.getAddress());
            stmt.setString(7, vo.getZip());
            stmt.setString(8, vo.getState());
            stmt.setString(9, vo.getSecurityQuestion());
            stmt.setString(10, vo.getSecurityAnswer());
            stmt.executeUpdate();
        }
    }

    private static String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120000, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
            spec.clearPassword();
            return "pbkdf2-sha256$120000$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Could not hash password.", e);
        }
    }

    private static boolean verifyPassword(String password, String encoded) {
        if (encoded == null || !encoded.startsWith("pbkdf2-sha256$")) {
            return false;
        }
        try {
            String[] parts = encoded.split("\\$");
            if (parts.length != 4) {
                return false;
            }
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, expected.length * 8);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
            spec.clearPassword();
            if (actual.length != expected.length) {
                return false;
            }
            int difference = 0;
            for (int i = 0; i < actual.length; i++) {
                difference |= actual[i] ^ expected[i];
            }
            return difference == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
