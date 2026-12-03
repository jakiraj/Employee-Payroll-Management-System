package model;

import java.math.BigDecimal;

public record DeductionData(String employeeId, String firstName, String lastName,
        BigDecimal salary, BigDecimal amount, String reason, int madeBy) {}
