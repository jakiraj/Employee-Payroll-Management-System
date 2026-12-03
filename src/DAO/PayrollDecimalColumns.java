package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

final class PayrollDecimalColumns {
    private PayrollDecimalColumns() {}

    static void check(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            ResultSetMetaData columns = result.getMetaData();
            for (int i = 1; i <= columns.getColumnCount(); i++) {
                if (columns.getScale(i) < 2) {
                    throw new SQLException("Apply the payroll decimal migrations before saving.");
                }
            }
        }
    }
}
