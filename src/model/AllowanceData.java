package model;

import java.math.BigDecimal;

public record AllowanceData(String employeeId, String firstName, String lastName,
        BigDecimal salary, BigDecimal medical, BigDecimal bonus, BigDecimal other,
        int overtime, BigDecimal rate, BigDecimal total) {}
