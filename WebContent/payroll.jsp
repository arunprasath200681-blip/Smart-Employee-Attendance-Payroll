<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.math.BigDecimal, com.payroll.model.Payroll, com.payroll.util.HtmlUtil" %>
<%
    request.setAttribute("activeNav", "payroll");
    String ctx = request.getContextPath();
    List<Payroll> payrollList = (List<Payroll>) request.getAttribute("payrollList");
    BigDecimal totalNetPayroll = (BigDecimal) request.getAttribute("totalNetPayroll");
    Integer selectedMonth = (Integer) request.getAttribute("selectedMonth");
    Integer selectedYear = (Integer) request.getAttribute("selectedYear");
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Monthly Payroll - Smart Employee Attendance &amp; Payroll</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <jsp:include page="/includes/navbar.jsp" />

    <div class="container">
        <div class="page-header">
            <div>
                <h1 class="page-title">Monthly Payroll</h1>
                <p class="page-subtitle">Automatically calculated from attendance records &bull; Net Salary = (Base Salary / Days in Month) &times; (Present + 0.5 &times; Half-Day)</p>
            </div>
        </div>

        <% if (msg != null && !msg.isEmpty()) { %>
            <div class="alert alert-success"><%= HtmlUtil.esc(msg) %></div>
        <% } %>
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-error"><%= HtmlUtil.esc(error) %></div>
        <% } %>

        <div class="card">
            <h2 class="card-title">Select Month &amp; Generate Salary</h2>
            <div style="display: flex; justify-content: space-between; align-items: flex-end; flex-wrap: wrap; gap: 16px;">
                <form action="<%= ctx %>/payroll" method="get" class="form-inline">
                    <div class="form-group">
                        <label for="month">Month</label>
                        <select id="month" name="month" class="form-control">
                            <% for (int m = 1; m <= 12; m++) { %>
                                <option value="<%= m %>" <%= (selectedMonth != null && selectedMonth == m) ? "selected" : "" %>>
                                    <%= HtmlUtil.monthName(m) %>
                                </option>
                            <% } %>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="year">Year</label>
                        <input type="number" id="year" name="year" class="form-control" min="2000" max="2100"
                               value="<%= selectedYear != null ? selectedYear : 2026 %>">
                    </div>
                    <button type="submit" class="btn btn-secondary">View Payroll</button>
                </form>

                <form action="<%= ctx %>/payroll" method="post" class="form-inline">
                    <input type="hidden" name="month" value="<%= selectedMonth != null ? selectedMonth : 1 %>">
                    <input type="hidden" name="year" value="<%= selectedYear != null ? selectedYear : 2026 %>">
                    <button type="submit" class="btn btn-success">
                        Generate / Recalculate <%= selectedMonth != null ? HtmlUtil.monthName(selectedMonth) : "" %> <%= selectedYear != null ? selectedYear : "" %> Payroll
                    </button>
                </form>
            </div>
        </div>

        <div class="card">
            <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid #e2e8f0;">
                <h2 style="font-size: 1.1rem; font-weight: 600; color: #0f172a;">
                    Payroll Register &mdash; <%= selectedMonth != null ? HtmlUtil.monthName(selectedMonth) : "" %> <%= selectedYear != null ? selectedYear : "" %>
                </h2>
                <div style="font-size: 1rem; font-weight: 700; color: #0369a1;">
                    Total Net Payout: &#8377;<%= totalNetPayroll != null ? totalNetPayroll : "0.00" %>
                </div>
            </div>

            <div class="table-responsive">
                <% if (payrollList == null || payrollList.isEmpty()) { %>
                    <div class="empty-state">
                        No payroll generated for <%= selectedMonth != null ? HtmlUtil.monthName(selectedMonth) : "" %> <%= selectedYear != null ? selectedYear : "" %>.
                        Click <strong>Generate / Recalculate</strong> above or take attendance first.
                    </div>
                <% } else { %>
                    <table>
                        <thead>
                            <tr>
                                <th>Emp Code</th>
                                <th>Employee Name</th>
                                <th>Department</th>
                                <th class="text-right">Days</th>
                                <th class="text-right">Present</th>
                                <th class="text-right">Half Day</th>
                                <th class="text-right">Absent</th>
                                <th class="text-right">Leave</th>
                                <th class="text-right">Base Salary</th>
                                <th class="text-right">Deductions</th>
                                <th class="text-right">Net Salary</th>
                                <th>Payslip</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Payroll p : payrollList) { %>
                                <tr>
                                    <td><strong><%= HtmlUtil.esc(p.getEmpCode()) %></strong></td>
                                    <td><%= HtmlUtil.esc(p.getEmpName()) %></td>
                                    <td><%= HtmlUtil.esc(p.getDepartment()) %></td>
                                    <td class="text-right"><%= p.getWorkingDays() %></td>
                                    <td class="text-right"><%= p.getPresentDays() %></td>
                                    <td class="text-right"><%= p.getHalfDays() %></td>
                                    <td class="text-right"><%= p.getAbsentDays() %></td>
                                    <td class="text-right"><%= p.getLeaveDays() %></td>
                                    <td class="text-right">&#8377;<%= p.getBaseSalary() %></td>
                                    <td class="text-right">&#8377;<%= p.getDeductions() %></td>
                                    <td class="text-right"><strong>&#8377;<%= p.getNetSalary() %></strong></td>
                                    <td>
                                        <a href="<%= ctx %>/payroll?action=payslip&id=<%= p.getPayrollId() %>" class="btn btn-primary btn-sm">Payslip</a>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                <% } %>
            </div>
        </div>
    </div>
</body>
</html>
