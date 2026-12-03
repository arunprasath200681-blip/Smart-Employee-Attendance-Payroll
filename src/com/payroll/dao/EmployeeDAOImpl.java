package com.payroll.dao;

import com.payroll.model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAOImpl implements EmployeeDAO {

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setEmpId(rs.getInt("emp_id"));
        emp.setEmpCode(rs.getString("emp_code"));
        emp.setFullName(rs.getString("full_name"));
        emp.setEmail(rs.getString("email"));
        emp.setDepartment(rs.getString("department"));
        emp.setDesignation(rs.getString("designation"));
        emp.setBaseSalary(rs.getBigDecimal("base_salary"));
        emp.setJoinDate(rs.getDate("join_date"));
        emp.setStatus(rs.getString("status"));
        return emp;
    }

    @Override
    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT emp_id, emp_code, full_name, email, department, designation, base_salary, join_date, status "
                   + "FROM employee ORDER BY emp_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Employee> getActiveEmployees() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT emp_id, emp_code, full_name, email, department, designation, base_salary, join_date, status "
                   + "FROM employee WHERE status = 'ACTIVE' ORDER BY emp_code ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public Employee getEmployeeById(int empId) throws SQLException {
        String sql = "SELECT emp_id, emp_code, full_name, email, department, designation, base_salary, join_date, status "
                   + "FROM employee WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean addEmployee(Employee emp) throws SQLException {
        String sql = "INSERT INTO employee (emp_code, full_name, email, department, designation, base_salary, join_date, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getEmpCode());
            ps.setString(2, emp.getFullName());
            ps.setString(3, emp.getEmail());
            ps.setString(4, emp.getDepartment());
            ps.setString(5, emp.getDesignation());
            ps.setBigDecimal(6, emp.getBaseSalary());
            ps.setDate(7, emp.getJoinDate());
            ps.setString(8, emp.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateEmployee(Employee emp) throws SQLException {
        String sql = "UPDATE employee SET emp_code = ?, full_name = ?, email = ?, department = ?, "
                   + "designation = ?, base_salary = ?, join_date = ?, status = ? WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getEmpCode());
            ps.setString(2, emp.getFullName());
            ps.setString(3, emp.getEmail());
            ps.setString(4, emp.getDepartment());
            ps.setString(5, emp.getDesignation());
            ps.setBigDecimal(6, emp.getBaseSalary());
            ps.setDate(7, emp.getJoinDate());
            ps.setString(8, emp.getStatus());
            ps.setInt(9, emp.getEmpId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteEmployee(int empId) throws SQLException {
        String sql = "DELETE FROM employee WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int countEmployees() throws SQLException {
        String sql = "SELECT COUNT(*) FROM employee WHERE status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
