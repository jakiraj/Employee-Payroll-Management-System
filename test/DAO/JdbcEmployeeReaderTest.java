package DAO;

import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.sql.SQLException;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

public class JdbcEmployeeReaderTest {
    @Test
    public void rejectsBlankIdBeforeOpeningConnection() {
        JdbcEmployeeReader reader = new JdbcEmployeeReader(() -> {
            throw new AssertionError("A blank ID should not open a connection");
        });

        assertThrows(ValidationException.class, () -> reader.findById("   "));
    }

    @Test
    public void preservesTheCauseWhenOpeningTheConnectionFails() {
        SQLException failure = new SQLException("Connection unavailable");
        JdbcEmployeeReader reader = new JdbcEmployeeReader(() -> {
            throw failure;
        });

        PersistenceException error = assertThrows(PersistenceException.class, () -> reader.findById("1"));

        assertSame(failure, error.getCause());
    }
}
