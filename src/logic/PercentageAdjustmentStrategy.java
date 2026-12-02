package logic;

import contracts.SalaryAdjustmentStrategy;
import java.math.BigDecimal;

public class PercentageAdjustmentStrategy implements SalaryAdjustmentStrategy {
    @Override
    public BigDecimal adjust(BigDecimal salary, BigDecimal percent) {
        BigDecimal increase = salary.multiply(percent.movePointLeft(2));
        return MoneyRules.round(salary.add(increase));
    }
}
