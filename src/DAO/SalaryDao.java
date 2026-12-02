package DAO;

import contracts.SalaryRepository;
import exceptions.PersistenceException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class SalaryDao implements SalaryRepository {
    private final ConnectionProvider connectionProvider;

    public SalaryDao() {
        this(DatabaseHelper::getConnection);
    }

    public SalaryDao(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<BigDecimal> findSalary(String employeeId) {
        try (Connection connection = connectionProvider.openConnection()) {
            return readSalary(connection, employeeId);
        } catch (SQLException | IllegalStateException e) {
            throw new PersistenceException("Could not read the salary.", e);
        }
    }

    @Override
    public boolean updateSalary(String employeeId, BigDecimal currentSalary, BigDecimal newSalary) {
        String sql = "UPDATE employee SET salary = ? WHERE emp_id = ? AND salary = ?";
        try (Connection connection = connectionProvider.openConnection()) {
            connection.setAutoCommit(false);
            try {
                int updatedRows;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setBigDecimal(1, newSalary);
                    statement.setString(2, employeeId);
                    statement.setBigDecimal(3, currentSalary);
                    updatedRows = statement.executeUpdate();
                }
                if (updatedRows == 0) {
                    connection.rollback();
                    return false;
                }
                BigDecimal savedSalary = readSalary(connection, employeeId)
                        .orElseThrow(() -> new SQLException("The updated salary could not be read."));
                if (savedSalary.compareTo(newSalary) != 0) {
                    throw new SQLException("The salary column could not store the exact amount.");
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException | IllegalStateException e) {
            throw new PersistenceException("Could not save the salary. Check the database and salary column.", e);
        }
    }

    public void update(String employeeId, String salary) {
        BigDecimal currentSalary = findSalary(employeeId)
                .orElseThrow(() -> new PersistenceException("Employee not found.", null));
        BigDecimal newSalary = new BigDecimal(salary);
        if (currentSalary.compareTo(newSalary) != 0 && !updateSalary(employeeId, currentSalary, newSalary)) {
            throw new PersistenceException("The salary changed. Search for the employee again.", null);
        }
    }

    private Optional<BigDecimal> readSalary(Connection connection, String employeeId) throws SQLException {
        String sql = "SELECT salary FROM employee WHERE emp_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employeeId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(result.getBigDecimal("salary")) : Optional.empty();
            }
        }
    }
}
