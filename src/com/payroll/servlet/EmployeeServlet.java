package com.payroll.servlet;

import com.payroll.dao.EmployeeDAO;
import com.payroll.dao.EmployeeDAOImpl;
import com.payroll.model.Employee;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class EmployeeServlet extends HttpServlet {
    private EmployeeDAO employeeDAO;

    @Override
    public void init() {
        employeeDAO = new EmployeeDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("edit".equals(action)) {
                int empId = Integer.parseInt(req.getParameter("id"));
                Employee editEmp = employeeDAO.getEmployeeById(empId);
                req.setAttribute("editEmployee", editEmp);
            }
            List<Employee> employees = employeeDAO.getAllEmployees();
            req.setAttribute("employees", employees);
        } catch (SQLException | NumberFormatException e) {
            req.setAttribute("error", "Error loading employees: " + e.getMessage());
        }
        req.getRequestDispatcher("/employees.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String ctx = req.getContextPath();

        try {
            if ("add".equals(action) || "update".equals(action)) {
                Employee emp = new Employee();
                emp.setEmpCode(req.getParameter("empCode").trim());
                emp.setFullName(req.getParameter("fullName").trim());
                emp.setEmail(req.getParameter("email").trim());
                emp.setDepartment(req.getParameter("department").trim());
                emp.setDesignation(req.getParameter("designation").trim());
                emp.setBaseSalary(new BigDecimal(req.getParameter("baseSalary").trim()));
                emp.setJoinDate(Date.valueOf(req.getParameter("joinDate").trim()));
                emp.setStatus(req.getParameter("status").trim());

                if ("update".equals(action)) {
                    emp.setEmpId(Integer.parseInt(req.getParameter("empId")));
                    employeeDAO.updateEmployee(emp);
                    resp.sendRedirect(ctx + "/employees?msg=Employee+updated+successfully");
                } else {
                    employeeDAO.addEmployee(emp);
                    resp.sendRedirect(ctx + "/employees?msg=Employee+added+successfully");
                }
                return;
            } else if ("delete".equals(action)) {
                int empId = Integer.parseInt(req.getParameter("empId"));
                employeeDAO.deleteEmployee(empId);
                resp.sendRedirect(ctx + "/employees?msg=Employee+deleted+successfully");
                return;
            }
        } catch (SQLException | IllegalArgumentException e) {
            req.setAttribute("error", "Operation failed: " + e.getMessage());
            doGet(req, resp);
            return;
        }

        resp.sendRedirect(ctx + "/employees");
    }
}
