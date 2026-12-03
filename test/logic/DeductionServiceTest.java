package logic;

import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.DeductionData;
import model.EmployeeInfo;
import model.UserSession;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Test;

public class DeductionServiceTest {
    private final List<DeductionData> saved = new ArrayList<>();
    private final SessionManager sessions = new SessionManager();
    private final EmployeeInfo employee = new EmployeeInfo("12", "Demo", "Worker", null, "HR",
            "Staff", null, null, null, new BigDecimal("16550.25"));
    private final DeductionService service = new DeductionService(
            id -> "12".equals(id) ? Optional.of(employee) : Optional.empty(), saved::add, sessions);

    @Test
    public void calculatesFixedAndPercentageDeductions() {
        assertEquals(new BigDecimal("1655.03"), service.calculate("12", "10", true).amount());
        assertEquals(new BigDecimal("16549.90"), service.calculate("12", ".35", false).remainingSalary());
        assertEquals(List.of(), saved);
    }

    @Test
    public void savesTheCurrentUserIdWithTheDeduction() {
        sessions.startSession(new UserSession(17, "admin", "Admin"));
        service.save("12", ".35", false, "  Adjustment  ");

        assertEquals(List.of(new DeductionData("12", "Demo", "Worker", new BigDecimal("16550.25"),
                new BigDecimal("0.35"), "Adjustment", 17)), saved);
    }

    @Test
    public void rejectsLoggedOutSavesAndInvalidDetails() {
        assertThrows(ValidationException.class, () -> service.save("12", ".35", false, "Adjustment"));
        sessions.startSession(new UserSession(17, "admin", "Admin"));
        assertThrows(ValidationException.class, () -> service.save("12", "-2", true, "Adjustment"));
        assertThrows(ValidationException.class, () -> service.save("12", "1", false, " "));
        assertThrows(ValidationException.class, () -> service.save("12", "1", false, "a".repeat(46)));
        assertThrows(ValidationException.class, () -> service.save("13", "1", false, "Adjustment"));
        assertEquals(List.of(), saved);
    }

    @Test
    public void reportsAFailedSave() {
        sessions.startSession(new UserSession(17, "admin", "Admin"));
        PersistenceException error = new PersistenceException("Could not save.", null);
        DeductionService failingService = new DeductionService(id -> Optional.of(employee), deduction -> {
            throw error;
        }, sessions);

        assertEquals(error, assertThrows(PersistenceException.class,
                () -> failingService.save("12", "1", false, "Adjustment")));
    }
}
