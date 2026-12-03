<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.math.BigDecimal, com.payroll.model.Payroll, com.payroll.util.HtmlUtil" %>
<%
    request.setAttribute("activeNav", "dashboard");
    String ctx = request.getContextPath();
    Integer totalEmployees = (Integer) request.getAttribute("totalEmployees");
    Integer presentToday = (Integer) request.getAttribute("presentToday");
    BigDecimal totalPayroll = (BigDecimal) request.getAttribute("totalPayroll");
    Integer currentMonth = (Integer) request.getAttribute("currentMonth");
    Integer currentYear = (Integer) request.getAttribute("currentYear");
    String todayDate = (String) request.getAttribute("todayDate");
    List<Payroll> recentPayrolls = (List<Payroll>) request.getAttribute("recentPayrolls");
    String dbError = (String) request.getAttribute("dbError");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Smart Employee Attendance &amp; Payroll</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <jsp:include page="/includes/navbar.jsp" />

    <div class="container">
        <div class="page-header">
            <div>
                <h1 class="page-title">System Overview</h1>
                <p class="page-subtitle">Live data from MySQL database &bull; Date: <%= HtmlUtil.esc(todayDate) %></p>
            </div>
            <div class="action-group">
                <a href="<%= ctx %>/attendance" class="btn btn-primary">Take Attendance</a>
                <a href="<%= ctx %>/payroll" class="btn btn-success">View Monthly Payroll</a>
            </div>
        </div>

        <% if (dbError != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.esc(dbError) %></div>
        <% } %>

        <div class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Active Employees</div>
                <div class="kpi-value"><%= totalEmployees != null ? totalEmployees : 0 %></div>
                <div class="kpi-note">Stored in <code>employee</code> table</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Present Today</div>
                <div class="kpi-value"><%= presentToday != null ? presentToday : 0 %></div>
                <div class="kpi-note">Present or Half-Day on <%= HtmlUtil.esc(todayDate) %></div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Monthly Net Payroll</div>
                <div class="kpi-value">&#8377;<%= totalPayroll != null ? totalPayroll : "0.00" %></div>
                <div class="kpi-note">
                    <%= currentMonth != null ? HtmlUtil.monthName(currentMonth) : "" %> <%= currentYear != null ? currentYear : "" %>
                </div>
            </div>
        </div>

        <div class="card">
            <h2 class="card-title">
                Current Month Payroll Summary
                (<%= currentMonth != null ? HtmlUtil.monthName(currentMonth) : "" %> <%= currentYear != null ? currentYear : "" %>)
            </h2>
            <div class="table-responsive">
                <% if (recentPayrolls == null || recentPayrolls.isEmpty()) { %>
                    <div class="empty-state">
                        No payroll records found for this month yet. Add employees and take attendance to generate monthly salary automatically.
                    </div>
                <% } else { %>
                    <table>
                        <thead>
                            <tr>
                                <th>Emp Code</th>
                                <th>Employee Name</th>
                                <th>Department</th>
                                <th class="text-right">Present</th>
                                <th class="text-right">Half Day</th>
                                <th class="text-right">Absent</th>
                                <th class="text-right">Base Salary</th>
                                <th class="text-right">Net Salary</th>
                                <th>Payslip</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Payroll p : recentPayrolls) { %>
                                <tr>
                                    <td><strong><%= HtmlUtil.esc(p.getEmpCode()) %></strong></td>
                                    <td><%= HtmlUtil.esc(p.getEmpName()) %></td>
                                    <td><%= HtmlUtil.esc(p.getDepartment()) %></td>
                                    <td class="text-right"><%= p.getPresentDays() %></td>
                                    <td class="text-right"><%= p.getHalfDays() %></td>
                                    <td class="text-right"><%= p.getAbsentDays() %></td>
                                    <td class="text-right">&#8377;<%= p.getBaseSalary() %></td>
                                    <td class="text-right"><strong>&#8377;<%= p.getNetSalary() %></strong></td>
                                    <td>
                                        <a href="<%= ctx %>/payroll?action=payslip&id=<%= p.getPayrollId() %>" class="btn btn-secondary btn-sm">View</a>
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
