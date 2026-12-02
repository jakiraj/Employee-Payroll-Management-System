package DAO;

import java.math.BigDecimal;
import java.sql.SQLException;

public class PayslipDao {
    private final DatabaseSession db;

    public PayslipDao(DatabaseSession db) {
        this.db = db;
    }

    public float calculateTotal(String employeeId, String salary) throws SQLException {
        String sql = "select * from deduction where emp_id= '" + employeeId + "'";
        db.ps = db.con.prepareStatement(sql);
        db.rs = db.ps.executeQuery();
        String value = db.rs.getString(5);
        String reason = db.rs.getString(6);
        db.rs.close();
        db.ps.close();

        String allowanceSql = "select * from allowance where emp_id= '" + employeeId + "'";
        db.ps = db.con.prepareStatement(allowanceSql);
        db.rs = db.ps.executeQuery();
        BigDecimal baseSalary = new BigDecimal(salary);
        BigDecimal allowance = db.rs.getBigDecimal(9);
        BigDecimal deduction = new BigDecimal(value);
        return baseSalary.add(allowance).subtract(deduction).floatValue();
    }
}
