package logic;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class MoneyRulesTest {
    @Test
    public void roundsDownBelowHalfACent() {
        assertEquals(new BigDecimal("10.00"), MoneyRules.round(new BigDecimal("10.004")));
    }

    @Test
    public void roundsUpAtHalfACent() {
        assertEquals(new BigDecimal("10.01"), MoneyRules.round(new BigDecimal("10.005")));
    }

    @Test
    public void roundsNegativeHalfAwayFromZero() {
        assertEquals(new BigDecimal("-10.01"), MoneyRules.round(new BigDecimal("-10.005")));
    }

    @Test
    public void givesWholeAmountsTwoDecimalPlaces() {
        assertEquals(new BigDecimal("10.00"), MoneyRules.round(new BigDecimal("10")));
    }
}
