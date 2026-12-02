package contracts;

import java.math.BigDecimal;
import java.util.Optional;

public interface SalaryRepository {
    Optional<BigDecimal> findSalary(String employeeId);

    boolean updateSalary(String employeeId, BigDecimal currentSalary, BigDecimal newSalary);
}
