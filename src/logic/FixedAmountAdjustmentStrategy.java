package logic;

import contracts.SalaryAdjustmentStrategy;
import java.math.BigDecimal;

public class FixedAmountAdjustmentStrategy implements SalaryAdjustmentStrategy {
    @Override
    public BigDecimal adjust(BigDecimal salary, BigDecimal amount) {
        return MoneyRules.round(salary.add(amount));
    }
}
