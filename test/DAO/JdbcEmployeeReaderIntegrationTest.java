package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import model.EmployeeInfo;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

public class JdbcEmployeeReaderIntegrationTest {
    private final JdbcEmployeeReader reader = new JdbcEmployeeReader(new DatabaseConnectionProvider());

    @Before
    public void requireMySql() {
        assumeTrue("Enable MySQL tests with -Dtest-sys-prop.payroll.test.mysql=true",
                Boolean.getBoolean("payroll.test.mysql"));
    }

    @Test
    public void readsEmployeeDetailsFromMySql() throws SQLException {
        String sql = "SELECT emp_id, f_name, l_name, salary FROM employee ORDER BY emp_id LIMIT 1";
        try (Connection connection = DatabaseHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            assertTrue("The integration database needs an employee", row.next());
            String id = row.getString("emp_id");

            EmployeeInfo employee = reader.findById(" " + id + " ").orElseThrow();

            assertEquals(id, employee.id());
            assertEquals(row.getString("f_name"), employee.firstName());
            assertEquals(row.getString("l_name"), employee.lastName());
            assertEquals(row.getBigDecimal("salary"), employee.baseSalary());
        }
    }

    @Test
    public void returnsEmptyForAnIdOutsideTheStoredIds() throws SQLException {
        String sql = "SELECT COALESCE(MAX(emp_id), 0) + 1 FROM employee";
        try (Connection connection = DatabaseHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            assertTrue(row.next());
            String missingId = row.getString(1);

            assertEquals(Optional.empty(), reader.findById(missingId));
        }
    }
}
