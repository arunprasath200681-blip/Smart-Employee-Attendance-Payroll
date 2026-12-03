# Smart Employee Attendance & Payroll Management System

A dynamic web application built with **Core Java, Java Servlets, JSP, CSS, JDBC (DAO Pattern), MySQL, and Apache Tomcat 9** — without Maven or JavaScript.

## Database Schema (3 Tables)
1. **`employee`** — Stores employee details (`emp_id`, `emp_code`, `full_name`, `email`, `department`, `designation`, `base_salary`, `join_date`, `status`).
2. **`attendance`** — Stores daily attendance (`attendance_id`, `emp_id`, `attendance_date`, `status`, `remarks`) with a unique constraint on `(emp_id, attendance_date)`.
3. **`payroll`** — Stores monthly generated salary (`payroll_id`, `emp_id`, `pay_month`, `pay_year`, `working_days`, `present_days`, `half_days`, `absent_days`, `leave_days`, `base_salary`, `deductions`, `net_salary`, `generated_at`) with a unique constraint on `(emp_id, pay_month, pay_year)`.

## How Salary Is Calculated Automatically
When attendance is saved for a date, the system automatically recalculates that employee's monthly payroll in the `payroll` table:
- `working_days` = number of days in the selected month
- `payable_days` = `present_days + (0.5 * half_days)`
- `net_salary` = `(base_salary / working_days) * payable_days`
- `deductions` = `base_salary - net_salary`

## Setup & Run Instructions
1. **Create the MySQL Database & Tables:**
   Run [database/schema.sql](database/schema.sql) in MySQL:
   ```sql
   SOURCE database/schema.sql;
   ```
2. **Configure Database Credentials (if needed):**
   Edit [src/db.properties](src/db.properties) (`db.url`, `db.username`, `db.password`).
3. **Start Tomcat:**
   Run `tomcat\bin\startup.bat` and open:
   `http://localhost:8080/SmartPayroll/`
