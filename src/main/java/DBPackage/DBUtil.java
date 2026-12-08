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
                    "jdbc:mysql://cis3270db.mysql.database.azure.com:3306/group2"
                            + "?sslMode=REQUIRED&allowPublicKeyRetrieval=true&serverTimezone=UTC");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DB_URL,
                AzureVault.getSecret("db-user"),
                AzureVault.getSecret("db-password"));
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
                String question = rs.getString("security_question");
                String answer = rs.getString("security_answer");

                if ("ADMIN".equalsIgnoreCase(role)) {
                    return outer.new Admin(id, firstName, lastName, address, zip, state,
                            vo.getUsername(), null, email, question, answer);
                }
                return outer.new Customer(id, firstName, lastName, address, zip, state,
                        vo.getUsername(), null, email, question, answer);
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
        String sql = "SELECT user_id, first_name, last_name, address, zip, state, email, "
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

    public int migratePlaintextSsns() throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                java.util.List<Integer> userIds = new java.util.ArrayList<>();
                java.util.List<String> ssns = new java.util.ArrayList<>();
                try (PreparedStatement select = conn.prepareStatement(
                        "SELECT user_id, ssn FROM users WHERE ssn IS NOT NULL AND ssn <> ''");
                     ResultSet rs = select.executeQuery()) {
                    while (rs.next()) {
                        String value = rs.getString("ssn");
                        if (!value.startsWith("kv1|")) {
                            userIds.add(rs.getInt("user_id"));
                            ssns.add(value);
                        }
                    }
                }

                try (PreparedStatement update = conn.prepareStatement(
                        "UPDATE users SET ssn = ? WHERE user_id = ?")) {
                    for (int i = 0; i < userIds.size(); i++) {
                        update.setString(1, AzureVault.encryptSsn(ssns.get(i)));
                        update.setInt(2, userIds.get(i));
                        update.addBatch();
                    }
                    update.executeBatch();
                }
                conn.commit();
                return userIds.size();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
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
