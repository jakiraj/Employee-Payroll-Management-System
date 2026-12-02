package contracts;

import java.math.BigDecimal;

public interface SalaryAdjustmentStrategy {
    BigDecimal adjust(BigDecimal salary, BigDecimal adjustment);
}
