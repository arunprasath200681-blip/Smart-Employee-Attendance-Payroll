package com.payroll.servlet;

import com.payroll.dao.PayrollDAO;
import com.payroll.dao.PayrollDAOImpl;
import com.payroll.model.Payroll;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PayrollServlet extends HttpServlet {
    private PayrollDAO payrollDAO;

    @Override
    public void init() {
        payrollDAO = new PayrollDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("payslip".equals(action)) {
                int payrollId = Integer.parseInt(req.getParameter("id"));
                Payroll payslip = payrollDAO.getPayrollById(payrollId);
                if (payslip == null) {
                    req.setAttribute("error", "Payslip not found.");
                } else {
                    req.setAttribute("payslip", payslip);
                }
                req.getRequestDispatcher("/payslip.jsp").forward(req, resp);
                return;
            }

            LocalDate today = LocalDate.now();
            String monthParam = req.getParameter("month");
            String yearParam = req.getParameter("year");
            int month = (monthParam != null && !monthParam.isEmpty())
                    ? Integer.parseInt(monthParam)
                    : today.getMonthValue();
            int year = (yearParam != null && !yearParam.isEmpty())
                    ? Integer.parseInt(yearParam)
                    : today.getYear();

            List<Payroll> payrollList = payrollDAO.getPayrollByMonth(month, year);
            BigDecimal totalNetPayroll = payrollDAO.getTotalNetPayroll(month, year);

            req.setAttribute("payrollList", payrollList);
            req.setAttribute("totalNetPayroll", totalNetPayroll);
            req.setAttribute("selectedMonth", month);
            req.setAttribute("selectedYear", year);
        } catch (SQLException | NumberFormatException e) {
            req.setAttribute("error", "Error loading payroll: " + e.getMessage());
        }

        req.getRequestDispatcher("/payroll.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String ctx = req.getContextPath();
        String monthParam = req.getParameter("month");
        String yearParam = req.getParameter("year");

        try {
            int month = Integer.parseInt(monthParam);
            int year = Integer.parseInt(yearParam);
            int count = payrollDAO.generateMonthlyPayroll(month, year);
            resp.sendRedirect(ctx + "/payroll?month=" + month + "&year=" + year
                    + "&msg=Generated+monthly+payroll+for+" + count + "+active+employee(s)");
        } catch (SQLException | NumberFormatException e) {
            req.setAttribute("error", "Failed to generate payroll: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
