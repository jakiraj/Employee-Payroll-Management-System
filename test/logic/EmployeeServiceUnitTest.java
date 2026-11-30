package logic;

import contracts.EmployeeReader;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.Optional;
import model.EmployeeInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmployeeServiceUnitTest {
    @Test
    public void returnsEmployeeProvidedByReader() {
        FakeEmployeeReader reader = new FakeEmployeeReader();
        EmployeeInfo employee = new EmployeeInfo(
                "1", "Sara", "Al", "2006-01-10", "IT", "Developer",
                "2020-06-01", "Engineer", "Active", new BigDecimal("15000.00"));
        reader.result = Optional.of(employee);
        EmployeeService service = new EmployeeService(reader);

        Optional<EmployeeInfo> result = service.findById("1");

        assertEquals(Optional.of(employee), result);
    }

    @Test
    public void trimsSearchIdBeforeCallingReader() {
        FakeEmployeeReader reader = new FakeEmployeeReader();
        EmployeeService service = new EmployeeService(reader);

        service.findById(" 1 ");

        assertEquals("1", reader.requestedId);
    }

    @Test
    public void callsReaderOnceForValidId() {
        FakeEmployeeReader reader = new FakeEmployeeReader();
        EmployeeService service = new EmployeeService(reader);

        service.findById("1");

        assertEquals(1, reader.calls);
    }

    @Test
    public void returnsEmptyWhenEmployeeDoesNotExist() {
        FakeEmployeeReader reader = new FakeEmployeeReader();
        EmployeeService service = new EmployeeService(reader);

        assertEquals(Optional.empty(), service.findById("999"));
        assertEquals("999", reader.requestedId);
    }

    @Test
    public void rejectsNullIdBeforeCallingReader() {
        assertInvalidId(null);
    }

    @Test
    public void rejectsEmptyIdBeforeCallingReader() {
        assertInvalidId("");
    }

    @Test
    public void rejectsWhitespaceIdBeforeCallingReader() {
        assertInvalidId(" \t ");
    }

    @Test
    public void keepsDatabaseFailureDistinctFromMissingEmployee() {
        FakeEmployeeReader reader = new FakeEmployeeReader();
        reader.failure = new PersistenceException(
                "Cannot read employee.", new Exception("Database unavailable"));
        EmployeeService service = new EmployeeService(reader);

        PersistenceException thrown = assertThrows(
                PersistenceException.class, () -> service.findById("1"));

        assertSame(reader.failure, thrown);
    }

    private void assertInvalidId(String id) {
        FakeEmployeeReader reader = new FakeEmployeeReader();
        EmployeeService service = new EmployeeService(reader);

        ValidationException thrown = assertThrows(
                ValidationException.class, () -> service.findById(id));

        assertEquals("Enter an employee ID.", thrown.getMessage());
        assertEquals(0, reader.calls);
    }

    private static class FakeEmployeeReader implements EmployeeReader {
        private Optional<EmployeeInfo> result = Optional.empty();
        private PersistenceException failure;
        private String requestedId;
        private int calls;

        @Override
        public Optional<EmployeeInfo> findById(String employeeId) {
            requestedId = employeeId;
            calls++;
            if (failure != null) {
                throw failure;
            }
            return result;
        }
    }
}
