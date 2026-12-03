package logic;

import contracts.DeductionRepository;
import contracts.EmployeeReader;
import contracts.SessionProvider;
import exceptions.ValidationException;
import java.math.BigDecimal;
import model.DeductionData;
import model.EmployeeInfo;
import model.UserSession;

public class DeductionService {
    private final EmployeeReader employees;
    private final DeductionRepository repository;
    private final SessionProvider sessions;

    public DeductionService(EmployeeReader employees, DeductionRepository repository, SessionProvider sessions) {
        this.employees = employees;
        this.repository = repository;
        this.sessions = sessions;
    }

    public Calculation calculate(String employeeId, String adjustment, boolean percentage) {
        BigDecimal value = MoneyRules.parseNonNegative(adjustment, percentage ? "Percentage" : "Amount");
        EmployeeInfo employee = employees.findById(employeeId)
                .orElseThrow(() -> new ValidationException("Employee not found."));
        BigDecimal amount = percentage ? employee.baseSalary().multiply(value.movePointLeft(2)) : value;
        return new Calculation(employee, MoneyRules.storedAmount(amount, "Deduction"));
    }

    public Calculation save(String employeeId, String adjustment, boolean percentage, String reason) {
        UserSession user = sessions.getCurrentSession()
                .orElseThrow(() -> new ValidationException("Sign in to save a deduction."));
        String description = reason == null ? "" : reason.strip();
        if (description.isEmpty() || description.codePointCount(0, description.length()) > 45) {
            throw new ValidationException("Enter a deduction reason of 1 to 45 characters.");
        }

        Calculation calculation = calculate(employeeId, adjustment, percentage);
        EmployeeInfo employee = calculation.employee();
        repository.save(new DeductionData(employee.id(), employee.firstName(), employee.lastName(),
                employee.baseSalary(), calculation.amount(), description, user.userId()));
        return calculation;
    }

    public record Calculation(EmployeeInfo employee, BigDecimal amount) {
        public BigDecimal remainingSalary() {
            return employee.baseSalary().subtract(amount);
        }
    }
}
