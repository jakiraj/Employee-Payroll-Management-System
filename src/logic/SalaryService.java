package logic;

import contracts.SalaryAdjustmentStrategy;
import contracts.SalaryRepository;
import exceptions.ValidationException;
import java.math.BigDecimal;

public class SalaryService {
    private final SalaryRepository repository;

    public SalaryService(SalaryRepository repository) {
        this.repository = repository;
    }

    public BigDecimal adjustSalary(String employeeId, BigDecimal adjustment,
            SalaryAdjustmentStrategy strategy) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new ValidationException("Select an employee first.");
        }
        if (strategy == null) {
            throw new ValidationException("Select an adjustment type.");
        }
        if (adjustment == null || adjustment.signum() < 0) {
            throw new ValidationException("Enter an adjustment of zero or more.");
        }

        BigDecimal currentSalary = repository.findSalary(employeeId)
                .orElseThrow(() -> new ValidationException("Employee not found."));
        BigDecimal newSalary = strategy.adjust(currentSalary, adjustment);
        if (newSalary.compareTo(currentSalary) != 0
                && !repository.updateSalary(employeeId, currentSalary, newSalary)) {
            throw new ValidationException("The salary changed. Search for the employee again.");
        }
        return newSalary;
    }
}
