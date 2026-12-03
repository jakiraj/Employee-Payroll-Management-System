package logic;

import contracts.AllowanceRepository;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.AllowanceData;
import model.EmployeeInfo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Test;

public class AllowanceServiceTest {
    private final FakeRepository repository = new FakeRepository();
    private final EmployeeInfo employee = new EmployeeInfo("12", "Demo", "Worker", null, "HR",
            "Staff", null, null, null, new BigDecimal("16550.25"));
    private final AllowanceService service = new AllowanceService(
            id -> "12".equals(id) ? Optional.of(employee) : Optional.empty(), repository);

    @Test
    public void calculatesOvertimeBeforeRoundingTheTotal() {
        AllowanceData allowance = service.calculate("12", "2", "10.25", "4.10", "0.15");

        assertEquals(new BigDecimal("82.75"), allowance.rate());
        assertEquals(new BigDecimal("262.75"), allowance.total());
        assertEquals(new BigDecimal("3.0"), service.overtimeHours(allowance.overtime()));
        assertEquals(List.of(), service.findAll());
    }

    @Test
    public void savesCurrentCalculation() {
        AllowanceData saved = service.save("12", "0", ".25", "0", "0");

        assertEquals(new BigDecimal("0.25"), saved.total());
        assertEquals("12", saved.employeeId());
        assertEquals(List.of(saved), service.findAll());
    }

    @Test
    public void rejectsInvalidInputAndMissingEmployees() {
        assertThrows(ValidationException.class, () -> service.save("12", "1.5", "0", "0", "0"));
        assertThrows(ValidationException.class, () -> service.save("12", "-1", "0", "0", "0"));
        assertThrows(ValidationException.class, () -> service.save("12", "0", "-1", "0", "0"));
        assertThrows(ValidationException.class, () -> service.save("12", "0", "0", "10000000000", "0"));
        assertThrows(ValidationException.class, () -> service.save("13", "0", "0", "0", "0"));

        assertEquals(List.of(), service.findAll());
    }

    @Test
    public void reportsAFailedSave() {
        PersistenceException error = new PersistenceException("Could not save.", null);
        repository.writeFailure = error;

        assertEquals(error, assertThrows(PersistenceException.class,
                () -> service.save("12", "0", "0", "0", "0")));
        assertEquals(List.of(), service.findAll());
    }

    private static class FakeRepository implements AllowanceRepository {
        private final List<AllowanceData> saved = new ArrayList<>();
        private PersistenceException writeFailure;

        @Override
        public void save(AllowanceData allowance) {
            if (writeFailure != null) {
                throw writeFailure;
            }
            saved.add(allowance);
        }

        @Override
        public List<AllowanceData> findAll() {
            return saved;
        }
    }
}
