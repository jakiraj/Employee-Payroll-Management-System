package logic;

import contracts.AllowanceRepository;
import contracts.EmployeeReader;
import exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.List;
import model.AllowanceData;
import model.EmployeeInfo;

public class AllowanceService {
    private static final BigDecimal OVERTIME_MULTIPLIER = new BigDecimal("1.5");
    private static final BigDecimal MONTHLY_HOURS = BigDecimal.valueOf(25 * 8);

    private final EmployeeReader employees;
    private final AllowanceRepository repository;

    public AllowanceService(EmployeeReader employees, AllowanceRepository repository) {
        this.employees = employees;
        this.repository = repository;
    }

    public AllowanceData calculate(String employeeId, String hours, String medical,
            String bonus, String other) {
        int overtime;
        try {
            overtime = Integer.parseInt(hours == null ? "" : hours.strip());
        } catch (NumberFormatException e) {
            throw new ValidationException("Enter a whole number of overtime hours.");
        }
        if (overtime < 0) {
            throw new ValidationException("Overtime hours must be zero or more.");
        }

        BigDecimal medicalAmount = MoneyRules.storedAmount(MoneyRules.parseNonNegative(medical, "Medical"), "Medical");
        BigDecimal bonusAmount = MoneyRules.storedAmount(MoneyRules.parseNonNegative(bonus, "Bonus"), "Bonus");
        BigDecimal otherAmount = MoneyRules.storedAmount(MoneyRules.parseNonNegative(other, "Other"), "Other");
        EmployeeInfo employee = employees.findById(employeeId)
                .orElseThrow(() -> new ValidationException("Employee not found."));
        BigDecimal salary = employee.baseSalary();
        BigDecimal rate = salary.divide(MONTHLY_HOURS);
        BigDecimal total = overtimeHours(overtime).multiply(rate)
                .add(medicalAmount).add(bonusAmount).add(otherAmount);

        return new AllowanceData(employee.id(), employee.firstName(), employee.lastName(), salary,
                medicalAmount, bonusAmount, otherAmount, overtime, MoneyRules.round(rate),
                MoneyRules.storedAmount(total, "Total allowance"));
    }

    public AllowanceData save(String employeeId, String hours, String medical, String bonus, String other) {
        AllowanceData allowance = calculate(employeeId, hours, medical, bonus, other);
        repository.save(allowance);
        return allowance;
    }

    public List<AllowanceData> findAll() {
        return repository.findAll();
    }

    public BigDecimal overtimeHours(int hours) {
        return BigDecimal.valueOf(hours).multiply(OVERTIME_MULTIPLIER);
    }
}
