USE smart_payroll_db;

-- 1. Sample Employees
INSERT INTO employee (emp_code, full_name, email, department, designation, base_salary, join_date, status) VALUES
('EMP001', 'Arun Kumar', 'arun.kumar@company.com', 'Engineering', 'Software Engineer', 62000.00, '2025-03-10', 'ACTIVE'),
('EMP002', 'Priya Sharma', 'priya.sharma@company.com', 'Human Resources', 'HR Executive', 46500.00, '2025-06-01', 'ACTIVE'),
('EMP003', 'Rahul Verma', 'rahul.verma@company.com', 'Finance', 'Accountant', 52700.00, '2024-11-15', 'ACTIVE'),
('EMP004', 'Sneha Patel', 'sneha.patel@company.com', 'Engineering', 'QA Analyst', 49600.00, '2025-08-20', 'ACTIVE');

-- 2. Sample Attendance (December 2026)
INSERT INTO attendance (emp_id, attendance_date, status, remarks) VALUES
(1, '2026-12-01', 'PRESENT', 'On time'),
(2, '2026-12-01', 'PRESENT', 'On time'),
(3, '2026-12-01', 'HALF_DAY', 'Morning shift'),
(4, '2026-12-01', 'PRESENT', 'On time'),
(1, '2026-12-02', 'PRESENT', 'On time'),
(2, '2026-12-02', 'ABSENT', 'Sick leave'),
(3, '2026-12-02', 'PRESENT', 'On time'),
(4, '2026-12-02', 'PRESENT', 'On time'),
(1, '2026-12-03', 'PRESENT', 'On time'),
(2, '2026-12-03', 'PRESENT', 'On time'),
(3, '2026-12-03', 'PRESENT', 'On time'),
(4, '2026-12-03', 'HALF_DAY', 'Personal work');
