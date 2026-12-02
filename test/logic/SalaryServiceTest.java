package logic;

import contracts.SalaryRepository;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Test;

public class SalaryServiceTest {
    @Test
    public void savesTheAdjustedSalaryForTheSelectedEmployee() {
        FakeSalaryRepository repository = new FakeSalaryRepository();
        SalaryService service = new SalaryService(repository);

        BigDecimal result = service.adjustSalary("12", new BigDecimal("10"),
                new PercentageAdjustmentStrategy());

        assertEquals(new BigDecimal("18205.00"), result);
        assertEquals(result, repository.salary);
        assertEquals(1, repository.updates);
    }

    @Test
    public void rejectsInvalidInputBeforeLookingUpTheSalary() {
        FakeSalaryRepository repository = new FakeSalaryRepository();
        SalaryService service = new SalaryService(repository);
        FixedAmountAdjustmentStrategy strategy = new FixedAmountAdjustmentStrategy();

        assertThrows(ValidationException.class, () -> service.adjustSalary(" ", BigDecimal.ONE, strategy));
        assertThrows(ValidationException.class, () -> service.adjustSalary("12", null, strategy));
        assertThrows(ValidationException.class, () -> service.adjustSalary("12", BigDecimal.ONE.negate(), strategy));
        assertThrows(ValidationException.class, () -> service.adjustSalary("12", BigDecimal.ONE, null));
        assertEquals(0, repository.lookups);
    }

    @Test
    public void reportsAnEmployeeWhoDoesNotExist() {
        FakeSalaryRepository repository = new FakeSalaryRepository();
        SalaryService service = new SalaryService(repository);

        assertThrows(ValidationException.class, () -> service.adjustSalary("13", BigDecimal.ONE,
                new FixedAmountAdjustmentStrategy()));
        assertEquals(0, repository.updates);
    }

    @Test
    public void doesNotWriteWhenTheSalaryStaysTheSame() {
        FakeSalaryRepository repository = new FakeSalaryRepository();
        SalaryService service = new SalaryService(repository);

        assertEquals(new BigDecimal("16550.00"), service.adjustSalary("12", BigDecimal.ZERO,
                new FixedAmountAdjustmentStrategy()));
        assertEquals(0, repository.updates);
    }

    @Test
    public void reportsAConcurrentSalaryChange() {
        FakeSalaryRepository repository = new FakeSalaryRepository();
        repository.salaryChanged = true;
        SalaryService service = new SalaryService(repository);

        assertThrows(ValidationException.class, () -> service.adjustSalary("12", BigDecimal.ONE,
                new FixedAmountAdjustmentStrategy()));
        assertEquals(new BigDecimal("16550"), repository.salary);
    }

    @Test
    public void reportsAWriteFailure() {
        FakeSalaryRepository repository = new FakeSalaryRepository();
        repository.writeFailure = new PersistenceException("Could not save the salary.", null);
        SalaryService service = new SalaryService(repository);

        assertEquals(repository.writeFailure, assertThrows(PersistenceException.class,
                () -> service.adjustSalary("12", BigDecimal.ONE, new FixedAmountAdjustmentStrategy())));
        assertEquals(new BigDecimal("16550"), repository.salary);
    }

    private static class FakeSalaryRepository implements SalaryRepository {
        private BigDecimal salary = new BigDecimal("16550");
        private int lookups;
        private int updates;
        private boolean salaryChanged;
        private PersistenceException writeFailure;

        @Override
        public Optional<BigDecimal> findSalary(String employeeId) {
            lookups++;
            return "12".equals(employeeId) ? Optional.of(salary) : Optional.empty();
        }

        @Override
        public boolean updateSalary(String employeeId, BigDecimal currentSalary, BigDecimal newSalary) {
            assertEquals("12", employeeId);
            assertEquals(salary, currentSalary);
            updates++;
            if (writeFailure != null) {
                throw writeFailure;
            }
            if (salaryChanged) {
                return false;
            }
            salary = newSalary;
            return true;
        }
    }
}
