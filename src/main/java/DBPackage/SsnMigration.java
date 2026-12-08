package DBPackage;

import java.sql.SQLException;

public final class SsnMigration {
    private SsnMigration() {
    }

    public static void main(String[] args) throws SQLException {
        int migrated = new DBUtil().migratePlaintextSsns();
        System.out.println("Encrypted " + migrated + " SSN record(s).");
    }
}
