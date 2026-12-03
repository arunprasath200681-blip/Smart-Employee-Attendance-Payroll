package com.payroll.dao;

import com.payroll.model.Employee;
import java.sql.SQLException;
import java.util.List;

public interface EmployeeDAO {
    List<Employee> getAllEmployees() throws SQLException;
    List<Employee> getActiveEmployees() throws SQLException;
    Employee getEmployeeById(int empId) throws SQLException;
    boolean addEmployee(Employee emp) throws SQLException;
    boolean updateEmployee(Employee emp) throws SQLException;
    boolean deleteEmployee(int empId) throws SQLException;
    int countEmployees() throws SQLException;
}
