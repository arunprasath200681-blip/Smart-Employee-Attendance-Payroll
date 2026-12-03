package com.payroll.servlet;

import com.payroll.dao.AttendanceDAO;
import com.payroll.dao.AttendanceDAOImpl;
import com.payroll.dao.EmployeeDAO;
import com.payroll.dao.EmployeeDAOImpl;
import com.payroll.dao.PayrollDAO;
import com.payroll.dao.PayrollDAOImpl;
import com.payroll.model.Payroll;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DashboardServlet extends HttpServlet {
    private EmployeeDAO employeeDAO;
    private AttendanceDAO attendanceDAO;
    private PayrollDAO payrollDAO;

    @Override
    public void init() {
        employeeDAO = new EmployeeDAOImpl();
        attendanceDAO = new AttendanceDAOImpl();
        payrollDAO = new PayrollDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        int year = today.getYear();

        try {
            int totalEmployees = employeeDAO.countEmployees();
            int presentToday = attendanceDAO.countPresentByDate(Date.valueOf(today));
            BigDecimal totalPayroll = payrollDAO.getTotalNetPayroll(month, year);
            List<Payroll> recentPayrolls = payrollDAO.getPayrollByMonth(month, year);

            req.setAttribute("totalEmployees", totalEmployees);
            req.setAttribute("presentToday", presentToday);
            req.setAttribute("totalPayroll", totalPayroll);
            req.setAttribute("currentMonth", month);
            req.setAttribute("currentYear", year);
            req.setAttribute("todayDate", today.toString());
            req.setAttribute("recentPayrolls", recentPayrolls);
        } catch (SQLException e) {
            req.setAttribute("dbError", "Database error: " + e.getMessage());
        }

        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}
