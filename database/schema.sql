CREATE DATABASE IF NOT EXISTS smart_payroll_db;
USE smart_payroll_db;

-- 1. Employee Table
CREATE TABLE IF NOT EXISTS employee (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    department VARCHAR(60) NOT NULL,
    designation VARCHAR(60) NOT NULL,
    base_salary DECIMAL(10, 2) NOT NULL,
    join_date DATE NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE'
);

-- 2. Attendance Table
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'HALF_DAY', 'LEAVE') NOT NULL,
    remarks VARCHAR(255),
    CONSTRAINT fk_attendance_emp FOREIGN KEY (emp_id) REFERENCES employee(emp_id) ON DELETE CASCADE,
    CONSTRAINT uq_emp_date UNIQUE (emp_id, attendance_date)
);

-- 3. Payroll Table (Monthly Salary)
CREATE TABLE IF NOT EXISTS payroll (
    payroll_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    pay_month INT NOT NULL,
    pay_year INT NOT NULL,
    working_days INT NOT NULL,
    present_days INT NOT NULL DEFAULT 0,
    half_days INT NOT NULL DEFAULT 0,
    absent_days INT NOT NULL DEFAULT 0,
    leave_days INT NOT NULL DEFAULT 0,
    base_salary DECIMAL(10, 2) NOT NULL,
    deductions DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    net_salary DECIMAL(10, 2) NOT NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payroll_emp FOREIGN KEY (emp_id) REFERENCES employee(emp_id) ON DELETE CASCADE,
    CONSTRAINT uq_emp_month_year UNIQUE (emp_id, pay_month, pay_year)
);
