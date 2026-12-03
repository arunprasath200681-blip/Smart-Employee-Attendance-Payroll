<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.payroll.model.Employee, com.payroll.model.Attendance, com.payroll.util.HtmlUtil" %>
<%
    request.setAttribute("activeNav", "attendance");
    String ctx = request.getContextPath();
    List<Employee> activeEmployees = (List<Employee>) request.getAttribute("activeEmployees");
    Map<Integer, Attendance> existingMap = (Map<Integer, Attendance>) request.getAttribute("existingMap");
    List<Attendance> monthlyHistory = (List<Attendance>) request.getAttribute("monthlyHistory");
    String selectedDate = (String) request.getAttribute("selectedDate");
    Integer selectedMonth = (Integer) request.getAttribute("selectedMonth");
    Integer selectedYear = (Integer) request.getAttribute("selectedYear");
    Integer selectedEmpId = (Integer) request.getAttribute("selectedEmpId");
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Take Attendance - Smart Employee Attendance &amp; Payroll</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <jsp:include page="/includes/navbar.jsp" />

    <div class="container">
        <div class="page-header">
            <div>
                <h1 class="page-title">Take Attendance</h1>
                <p class="page-subtitle">Saving attendance updates the attendance table and recalculates monthly payroll automatically</p>
            </div>
        </div>

        <% if (msg != null && !msg.isEmpty()) { %>
            <div class="alert alert-success"><%= HtmlUtil.esc(msg) %></div>
        <% } %>
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-error"><%= HtmlUtil.esc(error) %></div>
        <% } %>

        <div class="card">
            <h2 class="card-title">Select Attendance Date</h2>
            <form action="<%= ctx %>/attendance" method="get" class="form-inline">
                <div class="form-group">
                    <label for="date">Attendance Date</label>
                    <input type="date" id="date" name="date" class="form-control" required
                           value="<%= HtmlUtil.esc(selectedDate) %>">
                </div>
                <input type="hidden" name="month" value="<%= selectedMonth != null ? selectedMonth : "" %>">
                <input type="hidden" name="year" value="<%= selectedYear != null ? selectedYear : "" %>">
                <button type="submit" class="btn btn-secondary">Load Date</button>
            </form>
        </div>

        <div class="card">
            <h2 class="card-title">Mark Daily Attendance (<%= HtmlUtil.esc(selectedDate) %>)</h2>
            <% if (activeEmployees == null || activeEmployees.isEmpty()) { %>
                <div class="empty-state">
                    No active employees found. Please <a href="<%= ctx %>/employees">add employees</a> first.
                </div>
            <% } else { %>
                <form action="<%= ctx %>/attendance" method="post">
                    <input type="hidden" name="attendanceDate" value="<%= HtmlUtil.esc(selectedDate) %>">
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Emp Code</th>
                                    <th>Employee Name</th>
                                    <th>Department</th>
                                    <th>Status</th>
                                    <th>Remarks</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% for (Employee emp : activeEmployees) {
                                    Attendance existing = (existingMap != null) ? existingMap.get(emp.getEmpId()) : null;
                                    String currentStatus = (existing != null) ? existing.getStatus() : "PRESENT";
                                    String currentRemarks = (existing != null && existing.getRemarks() != null) ? existing.getRemarks() : "";
                                %>
                                    <tr>
                                        <td>
                                            <strong><%= HtmlUtil.esc(emp.getEmpCode()) %></strong>
                                            <input type="hidden" name="empId" value="<%= emp.getEmpId() %>">
                                        </td>
                                        <td><%= HtmlUtil.esc(emp.getFullName()) %></td>
                                        <td><%= HtmlUtil.esc(emp.getDepartment()) %></td>
                                        <td>
                                            <select name="status_<%= emp.getEmpId() %>" class="form-control" required>
                                                <option value="PRESENT" <%= "PRESENT".equals(currentStatus) ? "selected" : "" %>>PRESENT (1.0 day)</option>
                                                <option value="HALF_DAY" <%= "HALF_DAY".equals(currentStatus) ? "selected" : "" %>>HALF DAY (0.5 day)</option>
                                                <option value="ABSENT" <%= "ABSENT".equals(currentStatus) ? "selected" : "" %>>ABSENT (0.0 day)</option>
                                                <option value="LEAVE" <%= "LEAVE".equals(currentStatus) ? "selected" : "" %>>LEAVE (0.0 day)</option>
                                            </select>
                                        </td>
                                        <td>
                                            <input type="text" name="remarks_<%= emp.getEmpId() %>" class="form-control"
                                                   placeholder="Optional remarks"
                                                   value="<%= HtmlUtil.esc(currentRemarks) %>">
                                        </td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Save Attendance &amp; Update Payroll</button>
                    </div>
                </form>
            <% } %>
        </div>

        <div class="card">
            <h2 class="card-title">Monthly Attendance Log</h2>
            <form action="<%= ctx %>/attendance" method="get" class="form-inline" style="margin-bottom: 18px;">
                <input type="hidden" name="date" value="<%= HtmlUtil.esc(selectedDate) %>">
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
                <div class="form-group">
                    <label for="empFilter">Employee</label>
                    <select id="empFilter" name="empId" class="form-control">
                        <option value="">All Employees</option>
                        <% if (activeEmployees != null) {
                            for (Employee emp : activeEmployees) { %>
                                <option value="<%= emp.getEmpId() %>" <%= (selectedEmpId != null && selectedEmpId == emp.getEmpId()) ? "selected" : "" %>>
                                    <%= HtmlUtil.esc(emp.getEmpCode()) %> - <%= HtmlUtil.esc(emp.getFullName()) %>
                                </option>
                        <%  }
                        } %>
                    </select>
                </div>
                <button type="submit" class="btn btn-secondary">Filter Log</button>
            </form>

            <div class="table-responsive">
                <% if (monthlyHistory == null || monthlyHistory.isEmpty()) { %>
                    <div class="empty-state">No attendance records found for the selected month.</div>
                <% } else { %>
                    <table>
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Emp Code</th>
                                <th>Employee Name</th>
                                <th>Department</th>
                                <th>Status</th>
                                <th>Remarks</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Attendance att : monthlyHistory) { %>
                                <tr>
                                    <td><%= att.getAttendanceDate() %></td>
                                    <td><strong><%= HtmlUtil.esc(att.getEmpCode()) %></strong></td>
                                    <td><%= HtmlUtil.esc(att.getEmpName()) %></td>
                                    <td><%= HtmlUtil.esc(att.getDepartment()) %></td>
                                    <td>
                                        <span class="badge badge-<%= att.getStatus().toLowerCase() %>">
                                            <%= HtmlUtil.esc(att.getStatus()) %>
                                        </span>
                                    </td>
                                    <td><%= HtmlUtil.esc(att.getRemarks()) %></td>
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
