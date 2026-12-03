package DAO;

import contracts.AllowanceRepository;
import exceptions.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.AllowanceData;

public class AllowanceDao implements AllowanceRepository {
    private final ConnectionProvider connections;

    public AllowanceDao(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public void save(AllowanceData allowance) {
        String sql = "INSERT INTO allowance (emp_id, f_name, l_name, salary, medical, bonus, other, "
                + "overtime, rate, total_allowance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) AS incoming "
                + "ON DUPLICATE KEY UPDATE f_name = incoming.f_name, l_name = incoming.l_name, "
                + "salary = incoming.salary, medical = incoming.medical, bonus = incoming.bonus, "
                + "other = incoming.other, overtime = incoming.overtime, rate = incoming.rate, "
                + "total_allowance = incoming.total_allowance";
        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            PayrollDecimalColumns.check(connection,
                    "SELECT salary, medical, bonus, other, rate, total_allowance FROM allowance WHERE 1 = 0");
            statement.setString(1, allowance.employeeId());
            statement.setString(2, allowance.firstName());
            statement.setString(3, allowance.lastName());
            statement.setBigDecimal(4, allowance.salary());
            statement.setBigDecimal(5, allowance.medical());
            statement.setBigDecimal(6, allowance.bonus());
            statement.setBigDecimal(7, allowance.other());
            statement.setInt(8, allowance.overtime());
            statement.setBigDecimal(9, allowance.rate());
            statement.setBigDecimal(10, allowance.total());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Could not save the allowance. Check the database and decimal migrations.", e);
        }
    }

    @Override
    public List<AllowanceData> findAll() {
        String sql = "SELECT emp_id, f_name, l_name, salary, medical, bonus, other, overtime, rate, "
                + "total_allowance FROM allowance ORDER BY emp_id";
        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<AllowanceData> allowances = new ArrayList<>();
            while (result.next()) {
                allowances.add(new AllowanceData(result.getString("emp_id"), result.getString("f_name"),
                        result.getString("l_name"), result.getBigDecimal("salary"), result.getBigDecimal("medical"),
                        result.getBigDecimal("bonus"), result.getBigDecimal("other"), result.getInt("overtime"),
                        result.getBigDecimal("rate"), result.getBigDecimal("total_allowance")));
            }
            return allowances;
        } catch (SQLException e) {
            throw new PersistenceException("Could not load the allowances.", e);
        }
    }
}
