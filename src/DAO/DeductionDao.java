package DAO;

import contracts.DeductionRepository;
import exceptions.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.DeductionData;

public class DeductionDao implements DeductionRepository {
    private final ConnectionProvider connections;

    public DeductionDao(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public void save(DeductionData deduction) {
        String sql = "INSERT INTO deduction (emp_id, f_name, l_name, salary, deduct_amount, deduct_reason, made_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) AS incoming "
                + "ON DUPLICATE KEY UPDATE f_name = incoming.f_name, l_name = incoming.l_name, salary = incoming.salary, "
                + "deduct_amount = incoming.deduct_amount, deduct_reason = incoming.deduct_reason, made_by = incoming.made_by";
        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            PayrollDecimalColumns.check(connection, "SELECT salary, deduct_amount FROM deduction WHERE 1 = 0");
            statement.setString(1, deduction.employeeId());
            statement.setString(2, deduction.firstName());
            statement.setString(3, deduction.lastName());
            statement.setBigDecimal(4, deduction.salary());
            statement.setBigDecimal(5, deduction.amount());
            statement.setString(6, deduction.reason());
            statement.setString(7, Integer.toString(deduction.madeBy()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Could not save the deduction. Check the database and decimal migrations.", e);
        }
    }
}
