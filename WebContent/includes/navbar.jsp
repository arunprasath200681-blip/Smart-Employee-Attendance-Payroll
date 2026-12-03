<%
    String activeNav = (String) request.getAttribute("activeNav");
    String ctxPath = request.getContextPath();
%>
<nav class="navbar">
    <a class="navbar-brand" href="<%= ctxPath %>/dashboard">
        Smart <span>Attendance &amp; Payroll</span>
    </a>
    <ul class="nav-links">
        <li><a href="<%= ctxPath %>/dashboard" class="<%= "dashboard".equals(activeNav) ? "active" : "" %>">Dashboard</a></li>
        <li><a href="<%= ctxPath %>/employees" class="<%= "employees".equals(activeNav) ? "active" : "" %>">Employees</a></li>
        <li><a href="<%= ctxPath %>/attendance" class="<%= "attendance".equals(activeNav) ? "active" : "" %>">Take Attendance</a></li>
        <li><a href="<%= ctxPath %>/payroll" class="<%= "payroll".equals(activeNav) ? "active" : "" %>">Monthly Payroll</a></li>
    </ul>
</nav>
