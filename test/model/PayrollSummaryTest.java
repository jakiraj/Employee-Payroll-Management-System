package model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class PayrollSummaryTest {
    @Test
    public void usesTheBaseSalaryFromTheEmployee() {
        BigDecimal salary = new BigDecimal("15000.25");
        EmployeeInfo employee = new EmployeeInfo("1", "Sara", "Ali", "1995-01-10",
                "IT", "Developer", "2020-06-01", "Engineer", "Active", salary);
        PayrollSummary summary = new PayrollSummary(employee, new BigDecimal("100.00"),
                new BigDecimal("50.00"), new BigDecimal("15050.25"));

        assertEquals(salary, summary.baseSalary());
    }
}
