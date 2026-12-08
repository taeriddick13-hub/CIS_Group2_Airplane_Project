package DBPackage;

import common.VO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    public static final String DB_URL = "JDBC:mysql://cis3270db.mysql.database.azure.com:3306";
    public static final String DB_USER = "dbooker8";
    public static final String DB_PASSWORD = "Deandre12$";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public void login(VO vo) {
        return;
    }
}
