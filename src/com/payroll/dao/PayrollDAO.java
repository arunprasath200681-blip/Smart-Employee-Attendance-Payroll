package com.payroll.dao;

import com.payroll.model.Payroll;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface PayrollDAO {
    int generateMonthlyPayroll(int month, int year) throws SQLException;
    boolean generateMonthlyPayrollForEmployee(int empId, int month, int year) throws SQLException;
    List<Payroll> getPayrollByMonth(int month, int year) throws SQLException;
    Payroll getPayrollById(int payrollId) throws SQLException;
    BigDecimal getTotalNetPayroll(int month, int year) throws SQLException;
}
