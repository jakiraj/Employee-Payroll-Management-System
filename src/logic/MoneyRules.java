package logic;

import exceptions.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
//Applies a rounding rule on ammounts for example 10.005 becomes 10.01
public final class MoneyRules {
    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private MoneyRules() {}

    public static BigDecimal round(BigDecimal amount) {
        return amount.setScale(SCALE, ROUNDING_MODE);
    }

    static BigDecimal parseNonNegative(String input, String field) {
        String value = input == null ? "" : input.strip();
        if (!value.matches("[+]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new ValidationException(field + " must be a number of zero or more.");
        }
        return new BigDecimal(value);
    }

    static BigDecimal storedAmount(BigDecimal amount, String field) {
        BigDecimal rounded = round(amount);
        if (rounded.precision() > 12) {
            throw new ValidationException(field + " is too large.");
        }
        return rounded;
    }
}
