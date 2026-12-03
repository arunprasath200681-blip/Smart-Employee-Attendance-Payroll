<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.time.LocalDate, com.payroll.model.Employee, com.payroll.util.HtmlUtil" %>
<%
    request.setAttribute("activeNav", "employees");
    String ctx = request.getContextPath();
    List<Employee> employees = (List<Employee>) request.getAttribute("employees");
    Employee editEmp = (Employee) request.getAttribute("editEmployee");
    boolean isEdit = (editEmp != null);
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Employees - Smart Employee Attendance &amp; Payroll</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <jsp:include page="/includes/navbar.jsp" />

    <div class="container">
        <div class="page-header">
            <div>
                <h1 class="page-title">Employee Management</h1>
                <p class="page-subtitle">Add, edit, or manage employee records in the database</p>
            </div>
        </div>

        <% if (msg != null && !msg.isEmpty()) { %>
            <div class="alert alert-success"><%= HtmlUtil.esc(msg) %></div>
        <% } %>
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-error"><%= HtmlUtil.esc(error) %></div>
        <% } %>

        <div class="card">
            <h2 class="card-title"><%= isEdit ? "Edit Employee" : "Add New Employee" %></h2>
            <form action="<%= ctx %>/employees" method="post">
                <input type="hidden" name="action" value="<%= isEdit ? "update" : "add" %>">
                <% if (isEdit) { %>
                    <input type="hidden" name="empId" value="<%= editEmp.getEmpId() %>">
                <% } %>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="empCode">Employee Code</label>
                        <input type="text" id="empCode" name="empCode" class="form-control" required
                               placeholder="e.g. EMP001"
                               value="<%= isEdit ? HtmlUtil.esc(editEmp.getEmpCode()) : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="fullName">Full Name</label>
                        <input type="text" id="fullName" name="fullName" class="form-control" required
                               placeholder="Full Name"
                               value="<%= isEdit ? HtmlUtil.esc(editEmp.getFullName()) : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="email">Email Address</label>
                        <input type="email" id="email" name="email" class="form-control" required
                               placeholder="name@company.com"
                               value="<%= isEdit ? HtmlUtil.esc(editEmp.getEmail()) : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="department">Department</label>
                        <input type="text" id="department" name="department" class="form-control" required
                               placeholder="e.g. Engineering"
                               value="<%= isEdit ? HtmlUtil.esc(editEmp.getDepartment()) : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="designation">Designation</label>
                        <input type="text" id="designation" name="designation" class="form-control" required
                               placeholder="e.g. Software Engineer"
                               value="<%= isEdit ? HtmlUtil.esc(editEmp.getDesignation()) : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="baseSalary">Monthly Base Salary (&#8377;)</label>
                        <input type="number" id="baseSalary" name="baseSalary" class="form-control" required
                               step="0.01" min="0" placeholder="e.g. 45000.00"
                               value="<%= isEdit ? editEmp.getBaseSalary() : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="joinDate">Join Date</label>
                        <input type="date" id="joinDate" name="joinDate" class="form-control" required
                               value="<%= isEdit ? editEmp.getJoinDate().toString() : LocalDate.now().toString() %>">
                    </div>

                    <div class="form-group">
                        <label for="status">Status</label>
                        <select id="status" name="status" class="form-control" required>
                            <option value="ACTIVE" <%= isEdit && "ACTIVE".equals(editEmp.getStatus()) ? "selected" : "" %>>ACTIVE</option>
                            <option value="INACTIVE" <%= isEdit && "INACTIVE".equals(editEmp.getStatus()) ? "selected" : "" %>>INACTIVE</option>
                        </select>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        <%= isEdit ? "Update Employee" : "Save Employee" %>
                    </button>
                    <% if (isEdit) { %>
                        <a href="<%= ctx %>/employees" class="btn btn-secondary">Cancel</a>
                    <% } %>
                </div>
            </form>
        </div>

        <div class="card">
            <h2 class="card-title">Employee Directory</h2>
            <div class="table-responsive">
                <% if (employees == null || employees.isEmpty()) { %>
                    <div class="empty-state">
                        No employees in the database yet. Use the form above to add your first employee.
                    </div>
                <% } else { %>
                    <table>
                        <thead>
                            <tr>
                                <th>Code</th>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Department</th>
                                <th>Designation</th>
                                <th class="text-right">Base Salary</th>
                                <th>Join Date</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Employee emp : employees) { %>
                                <tr>
                                    <td><strong><%= HtmlUtil.esc(emp.getEmpCode()) %></strong></td>
                                    <td><%= HtmlUtil.esc(emp.getFullName()) %></td>
                                    <td><%= HtmlUtil.esc(emp.getEmail()) %></td>
                                    <td><%= HtmlUtil.esc(emp.getDepartment()) %></td>
                                    <td><%= HtmlUtil.esc(emp.getDesignation()) %></td>
                                    <td class="text-right">&#8377;<%= emp.getBaseSalary() %></td>
                                    <td><%= emp.getJoinDate() %></td>
                                    <td>
                                        <span class="badge badge-<%= emp.getStatus().toLowerCase() %>">
                                            <%= HtmlUtil.esc(emp.getStatus()) %>
                                        </span>
                                    </td>
                                    <td>
                                        <div class="action-group">
                                            <a href="<%= ctx %>/employees?action=edit&id=<%= emp.getEmpId() %>" class="btn btn-secondary btn-sm">Edit</a>
                                            <form action="<%= ctx %>/employees" method="post" style="display:inline;">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="empId" value="<%= emp.getEmpId() %>">
                                                <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                            </form>
                                        </div>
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
