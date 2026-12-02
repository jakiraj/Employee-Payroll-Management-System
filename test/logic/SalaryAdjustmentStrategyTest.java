package logic;

import contracts.SalaryAdjustmentStrategy;
import java.math.BigDecimal;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SalaryAdjustmentStrategyTest {
    @Test
    public void percentageUsesTheFullSalary() {
        SalaryAdjustmentStrategy strategy = new PercentageAdjustmentStrategy();

        assertEquals(new BigDecimal("18205.00"),
                strategy.adjust(new BigDecimal("16550"), new BigDecimal("10")));
    }

    @Test
    public void percentageRoundsTheFinalSalary() {
        SalaryAdjustmentStrategy strategy = new PercentageAdjustmentStrategy();

        assertEquals(new BigDecimal("105.01"),
                strategy.adjust(new BigDecimal("100.00"), new BigDecimal("5.005")));
    }

    @Test
    public void fixedAmountAddsToTheSalary() {
        SalaryAdjustmentStrategy strategy = new FixedAmountAdjustmentStrategy();

        assertEquals(new BigDecimal("16550.00"),
                strategy.adjust(new BigDecimal("16500"), new BigDecimal("50")));
    }

    @Test
    public void fixedAmountRoundsTheFinalSalary() {
        SalaryAdjustmentStrategy strategy = new FixedAmountAdjustmentStrategy();

        assertEquals(new BigDecimal("100.01"),
                strategy.adjust(new BigDecimal("99.99"), new BigDecimal("0.015")));
    }
}
