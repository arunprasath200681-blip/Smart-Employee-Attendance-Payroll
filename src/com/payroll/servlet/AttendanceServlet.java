package com.payroll.servlet;

import com.payroll.dao.AttendanceDAO;
import com.payroll.dao.AttendanceDAOImpl;
import com.payroll.dao.EmployeeDAO;
import com.payroll.dao.EmployeeDAOImpl;
import com.payroll.dao.PayrollDAO;
import com.payroll.dao.PayrollDAOImpl;
import com.payroll.model.Attendance;
import com.payroll.model.Employee;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceServlet extends HttpServlet {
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
        String dateParam = req.getParameter("date");
        LocalDate selectedDate = (dateParam != null && !dateParam.isEmpty())
                ? LocalDate.parse(dateParam)
                : today;

        String monthParam = req.getParameter("month");
        String yearParam = req.getParameter("year");
        int month = (monthParam != null && !monthParam.isEmpty())
                ? Integer.parseInt(monthParam)
                : selectedDate.getMonthValue();
        int year = (yearParam != null && !yearParam.isEmpty())
                ? Integer.parseInt(yearParam)
                : selectedDate.getYear();

        String empFilterParam = req.getParameter("empId");
        Integer empFilter = (empFilterParam != null && !empFilterParam.isEmpty())
                ? Integer.parseInt(empFilterParam)
                : null;

        try {
            List<Employee> activeEmployees = employeeDAO.getActiveEmployees();
            List<Attendance> dateRecords = attendanceDAO.getAttendanceByDate(Date.valueOf(selectedDate));
            Map<Integer, Attendance> existingMap = new HashMap<>();
            for (Attendance a : dateRecords) {
                existingMap.put(a.getEmpId(), a);
            }

            List<Attendance> monthlyHistory = attendanceDAO.getAttendanceByMonth(month, year, empFilter);

            req.setAttribute("activeEmployees", activeEmployees);
            req.setAttribute("existingMap", existingMap);
            req.setAttribute("monthlyHistory", monthlyHistory);
            req.setAttribute("selectedDate", selectedDate.toString());
            req.setAttribute("selectedMonth", month);
            req.setAttribute("selectedYear", year);
            req.setAttribute("selectedEmpId", empFilter);
        } catch (SQLException e) {
            req.setAttribute("error", "Error loading attendance: " + e.getMessage());
        }

        req.getRequestDispatcher("/attendance.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String ctx = req.getContextPath();
        String dateParam = req.getParameter("attendanceDate");

        try {
            LocalDate localDate = LocalDate.parse(dateParam);
            Date sqlDate = Date.valueOf(localDate);
            String[] empIds = req.getParameterValues("empId");

            if (empIds != null && empIds.length > 0) {
                List<Attendance> batch = new ArrayList<>();
                for (String empIdStr : empIds) {
                    int empId = Integer.parseInt(empIdStr);
                    String status = req.getParameter("status_" + empId);
                    String remarks = req.getParameter("remarks_" + empId);
                    if (status != null && !status.isEmpty()) {
                        Attendance att = new Attendance();
                        att.setEmpId(empId);
                        att.setAttendanceDate(sqlDate);
                        att.setStatus(status);
                        att.setRemarks(remarks != null ? remarks.trim() : "");
                        batch.add(att);
                    }
                }

                if (!batch.isEmpty()) {
                    attendanceDAO.saveBatchAttendance(batch);
                    // Automatically recalculate monthly payroll for the affected employees & month
                    int month = localDate.getMonthValue();
                    int year = localDate.getYear();
                    for (Attendance att : batch) {
                        payrollDAO.generateMonthlyPayrollForEmployee(att.getEmpId(), month, year);
                    }
                }
            }

            resp.sendRedirect(ctx + "/attendance?date=" + dateParam
                    + "&msg=Attendance+saved+and+monthly+payroll+updated+automatically");
        } catch (SQLException | IllegalArgumentException e) {
            req.setAttribute("error", "Failed to save attendance: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
