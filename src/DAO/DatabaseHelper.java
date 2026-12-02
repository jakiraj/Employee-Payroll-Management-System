
package DAO;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseHelper {
    public static Connection getConnection() {
        try {
            return new DatabaseConnectionProvider().openConnection();
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot connect to the payroll database. Check MySQL and payroll-db.properties.", e);
        }
    }
}
