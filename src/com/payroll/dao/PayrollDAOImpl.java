package com.payroll.dao;

import com.payroll.model.Payroll;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAOImpl implements PayrollDAO {

    private Payroll mapRow(ResultSet rs) throws SQLException {
        Payroll p = new Payroll();
        p.setPayrollId(rs.getInt("payroll_id"));
        p.setEmpId(rs.getInt("emp_id"));
        p.setEmpCode(rs.getString("emp_code"));
        p.setEmpName(rs.getString("full_name"));
        p.setDepartment(rs.getString("department"));
        p.setDesignation(rs.getString("designation"));
        p.setPayMonth(rs.getInt("pay_month"));
        p.setPayYear(rs.getInt("pay_year"));
        p.setWorkingDays(rs.getInt("working_days"));
        p.setPresentDays(rs.getInt("present_days"));
        p.setHalfDays(rs.getInt("half_days"));
        p.setAbsentDays(rs.getInt("absent_days"));
        p.setLeaveDays(rs.getInt("leave_days"));
        p.setBaseSalary(rs.getBigDecimal("base_salary"));
        p.setDeductions(rs.getBigDecimal("deductions"));
        p.setNetSalary(rs.getBigDecimal("net_salary"));
        p.setGeneratedAt(rs.getTimestamp("generated_at"));
        return p;
    }

    private void upsertPayrollRow(Connection conn, int empId, BigDecimal baseSalary,
                                  int month, int year, int workingDays,
                                  int presentDays, int halfDays, int absentDays, int leaveDays) throws SQLException {
        BigDecimal payableDays = BigDecimal.valueOf(presentDays)
                .add(BigDecimal.valueOf(halfDays).multiply(new BigDecimal("0.5")));

        BigDecimal perDaySalary = baseSalary.divide(BigDecimal.valueOf(workingDays), 6, RoundingMode.HALF_UP);
        BigDecimal netSalary = perDaySalary.multiply(payableDays).setScale(2, RoundingMode.HALF_UP);
        if (netSalary.compareTo(baseSalary) > 0) {
            netSalary = baseSalary.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal deductions = baseSalary.subtract(netSalary).setScale(2, RoundingMode.HALF_UP);
        if (deductions.compareTo(BigDecimal.ZERO) < 0) {
            deductions = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        String upsertSql = "INSERT INTO payroll "
                + "(emp_id, pay_month, pay_year, working_days, present_days, half_days, absent_days, leave_days, base_salary, deductions, net_salary) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "working_days = VALUES(working_days), "
                + "present_days = VALUES(present_days), "
                + "half_days = VALUES(half_days), "
                + "absent_days = VALUES(absent_days), "
                + "leave_days = VALUES(leave_days), "
                + "base_salary = VALUES(base_salary), "
                + "deductions = VALUES(deductions), "
                + "net_salary = VALUES(net_salary), "
                + "generated_at = CURRENT_TIMESTAMP";

        try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
            ps.setInt(1, empId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ps.setInt(4, workingDays);
            ps.setInt(5, presentDays);
            ps.setInt(6, halfDays);
            ps.setInt(7, absentDays);
            ps.setInt(8, leaveDays);
            ps.setBigDecimal(9, baseSalary);
            ps.setBigDecimal(10, deductions);
            ps.setBigDecimal(11, netSalary);
            ps.executeUpdate();
        }
    }

    @Override
    public int generateMonthlyPayroll(int month, int year) throws SQLException {
        int workingDays = YearMonth.of(year, month).lengthOfMonth();
        String querySql = "SELECT e.emp_id, e.base_salary, "
                + "COALESCE(SUM(CASE WHEN a.status = 'PRESENT' THEN 1 ELSE 0 END), 0) AS present_days, "
                + "COALESCE(SUM(CASE WHEN a.status = 'HALF_DAY' THEN 1 ELSE 0 END), 0) AS half_days, "
                + "COALESCE(SUM(CASE WHEN a.status = 'ABSENT' THEN 1 ELSE 0 END), 0) AS absent_days, "
                + "COALESCE(SUM(CASE WHEN a.status = 'LEAVE' THEN 1 ELSE 0 END), 0) AS leave_days "
                + "FROM employee e "
                + "LEFT JOIN attendance a ON e.emp_id = a.emp_id "
                + "AND MONTH(a.attendance_date) = ? AND YEAR(a.attendance_date) = ? "
                + "WHERE e.status = 'ACTIVE' "
                + "GROUP BY e.emp_id, e.base_salary";

        int count = 0;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(querySql)) {
                ps.setInt(1, month);
                ps.setInt(2, year);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        upsertPayrollRow(
                            conn,
                            rs.getInt("emp_id"),
                            rs.getBigDecimal("base_salary"),
                            month,
                            year,
                            workingDays,
                            rs.getInt("present_days"),
                            rs.getInt("half_days"),
                            rs.getInt("absent_days"),
                            rs.getInt("leave_days")
                        );
                        count++;
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return count;
    }

    @Override
    public boolean generateMonthlyPayrollForEmployee(int empId, int month, int year) throws SQLException {
        int workingDays = YearMonth.of(year, month).lengthOfMonth();
        String querySql = "SELECT e.emp_id, e.base_salary, "
                + "COALESCE(SUM(CASE WHEN a.status = 'PRESENT' THEN 1 ELSE 0 END), 0) AS present_days, "
                + "COALESCE(SUM(CASE WHEN a.status = 'HALF_DAY' THEN 1 ELSE 0 END), 0) AS half_days, "
                + "COALESCE(SUM(CASE WHEN a.status = 'ABSENT' THEN 1 ELSE 0 END), 0) AS absent_days, "
                + "COALESCE(SUM(CASE WHEN a.status = 'LEAVE' THEN 1 ELSE 0 END), 0) AS leave_days "
                + "FROM employee e "
                + "LEFT JOIN attendance a ON e.emp_id = a.emp_id "
                + "AND MONTH(a.attendance_date) = ? AND YEAR(a.attendance_date) = ? "
                + "WHERE e.emp_id = ? AND e.status = 'ACTIVE' "
                + "GROUP BY e.emp_id, e.base_salary";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(querySql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            ps.setInt(3, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    upsertPayrollRow(
                        conn,
                        rs.getInt("emp_id"),
                        rs.getBigDecimal("base_salary"),
                        month,
                        year,
                        workingDays,
                        rs.getInt("present_days"),
                        rs.getInt("half_days"),
                        rs.getInt("absent_days"),
                        rs.getInt("leave_days")
                    );
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<Payroll> getPayrollByMonth(int month, int year) throws SQLException {
        List<Payroll> list = new ArrayList<>();
        String sql = "SELECT p.*, e.emp_code, e.full_name, e.department, e.designation "
                   + "FROM payroll p "
                   + "INNER JOIN employee e ON p.emp_id = e.emp_id "
                   + "WHERE p.pay_month = ? AND p.pay_year = ? "
                   + "ORDER BY e.emp_code ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public Payroll getPayrollById(int payrollId) throws SQLException {
        String sql = "SELECT p.*, e.emp_code, e.full_name, e.department, e.designation "
                   + "FROM payroll p "
                   + "INNER JOIN employee e ON p.emp_id = e.emp_id "
                   + "WHERE p.payroll_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payrollId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public BigDecimal getTotalNetPayroll(int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(net_salary), 0.00) FROM payroll WHERE pay_month = ? AND pay_year = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
