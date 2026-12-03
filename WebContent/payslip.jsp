<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.payroll.model.Payroll, com.payroll.util.HtmlUtil" %>
<%
    request.setAttribute("activeNav", "payroll");
    String ctx = request.getContextPath();
    Payroll p = (Payroll) request.getAttribute("payslip");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Monthly Payslip - Smart Employee Attendance &amp; Payroll</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <jsp:include page="/includes/navbar.jsp" />

    <div class="container">
        <div class="no-print" style="margin-bottom: 18px; display: flex; justify-content: space-between; align-items: center;">
            <a href="<%= ctx %>/payroll<%= p != null ? ("?month=" + p.getPayMonth() + "&year=" + p.getPayYear()) : "" %>" class="btn btn-secondary">
                &larr; Back to Payroll
            </a>
            <span class="page-subtitle">Use browser Print (Ctrl+P) to print or save as PDF</span>
        </div>

        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.esc(error) %></div>
        <% } else if (p != null) { %>
            <div class="payslip-box">
                <div class="payslip-header">
                    <div>
                        <h1 style="font-size: 1.4rem; color: #0f172a;">Monthly Salary Payslip</h1>
                        <p style="color: #64748b; font-size: 0.9rem;">Smart Employee Attendance &amp; Payroll Management System</p>
                    </div>
                    <div style="text-align: right;">
                        <div style="font-weight: 700; font-size: 1.05rem;">
                            <%= HtmlUtil.monthName(p.getPayMonth()) %> <%= p.getPayYear() %>
                        </div>
                        <div style="font-size: 0.82rem; color: #64748b;">
                            Payslip #<%= p.getPayrollId() %>
                        </div>
                    </div>
                </div>

                <div class="payslip-meta">
                    <div><strong>Employee Code:</strong> <%= HtmlUtil.esc(p.getEmpCode()) %></div>
                    <div><strong>Department:</strong> <%= HtmlUtil.esc(p.getDepartment()) %></div>
                    <div><strong>Employee Name:</strong> <%= HtmlUtil.esc(p.getEmpName()) %></div>
                    <div><strong>Designation:</strong> <%= HtmlUtil.esc(p.getDesignation()) %></div>
                    <div><strong>Month Days:</strong> <%= p.getWorkingDays() %></div>
                    <div><strong>Generated At:</strong> <%= p.getGeneratedAt() %></div>
                </div>

                <table>
                    <thead>
                        <tr>
                            <th>Attendance &amp; Salary Breakdown</th>
                            <th class="text-right">Value</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td>Present Days (Full Pay)</td>
                            <td class="text-right"><%= p.getPresentDays() %></td>
                        </tr>
                        <tr>
                            <td>Half Days (50% Pay)</td>
                            <td class="text-right"><%= p.getHalfDays() %></td>
                        </tr>
                        <tr>
                            <td>Absent Days</td>
                            <td class="text-right"><%= p.getAbsentDays() %></td>
                        </tr>
                        <tr>
                            <td>Leave Days</td>
                            <td class="text-right"><%= p.getLeaveDays() %></td>
                        </tr>
                        <tr>
                            <td>Monthly Base Salary</td>
                            <td class="text-right">&#8377;<%= p.getBaseSalary() %></td>
                        </tr>
                        <tr>
                            <td>Attendance Deductions</td>
                            <td class="text-right">- &#8377;<%= p.getDeductions() %></td>
                        </tr>
                    </tbody>
                </table>

                <div class="payslip-total">
                    <span>Net Monthly Salary Payable</span>
                    <span>&#8377;<%= p.getNetSalary() %></span>
                </div>
            </div>
        <% } %>
    </div>
</body>
</html>
