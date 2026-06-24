CREATE DATABASE IF NOT EXISTS hris_db;
USE hris_db;

CREATE TABLE IF NOT EXISTS employees (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    department VARCHAR(50),
    position VARCHAR(50),
    salary DECIMAL(10, 2)
);

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('admin', 'user') NOT NULL,
    employee_id INT,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL
);

-- Insert a default admin user (password is 'admin123')
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin') ON DUPLICATE KEY UPDATE id=id;

-- RBAC tables
CREATE TABLE IF NOT EXISTS roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS permissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description VARCHAR(255),
    module VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS role_permissions (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

-- Seed default roles
INSERT INTO roles (name, description) VALUES ('admin', 'Full system access')
    ON DUPLICATE KEY UPDATE id=id;
INSERT INTO roles (name, description) VALUES ('user', 'Limited access for regular employees')
    ON DUPLICATE KEY UPDATE id=id;

-- Seed permissions
INSERT INTO permissions (name, description, module) VALUES
    ('dashboard.view', 'View dashboard overview', 'Dashboard'),
    ('employee.view', 'View employee list', 'Employees'),
    ('employee.create', 'Create new employees', 'Employees'),
    ('employee.edit', 'Edit existing employees', 'Employees'),
    ('employee.delete', 'Delete employees', 'Employees'),
    ('user.view', 'View user list', 'Users'),
    ('user.create', 'Create new users', 'Users'),
    ('user.edit', 'Edit users', 'Users'),
    ('user.delete', 'Delete users', 'Users'),
    ('attendance.view', 'View attendance records', 'Attendance'),
    ('attendance.clock', 'Clock in and out', 'Attendance'),
    ('payroll.view', 'View payroll records', 'Payroll'),
    ('payroll.generate', 'Generate payroll', 'Payroll'),
    ('rbac.manage', 'Manage roles and permissions', 'RBAC')
    ON DUPLICATE KEY UPDATE id=id;

-- Assign all permissions to admin role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'admin'
    ON DUPLICATE KEY UPDATE role_id=role_id;

-- Assign basic permissions to user role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'user' AND p.name IN ('employee.view', 'attendance.view', 'attendance.clock', 'payroll.view')
    ON DUPLICATE KEY UPDATE role_id=role_id;

CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    date DATE NOT NULL,
    time_in TIME,
    time_out TIME,
    status ENUM('Present', 'Absent', 'Leave') NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payroll (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    pay_period VARCHAR(20) NOT NULL,
    basic_salary DECIMAL(10, 2) NOT NULL,
    deductions DECIMAL(10, 2) DEFAULT 0,
    net_salary DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);


-- =========================================================
-- MIGRATION: Master Data for Departments and Positions
-- =========================================================

CREATE TABLE IF NOT EXISTS departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description VARCHAR(255),
    status ENUM('Active', 'Inactive') DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS positions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    status ENUM('Active', 'Inactive') DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE(department_id, name),
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT
);

-- Insert new permissions for Departments and Positions
INSERT INTO permissions (name, description, module) VALUES
    ('department.view', 'View departments', 'Departments'),
    ('department.create', 'Create new departments', 'Departments'),
    ('department.edit', 'Edit departments', 'Departments'),
    ('department.delete', 'Delete departments', 'Departments'),
    ('position.view', 'View positions', 'Positions'),
    ('position.create', 'Create new positions', 'Positions'),
    ('position.edit', 'Edit positions', 'Positions'),
    ('position.delete', 'Delete positions', 'Positions')
    ON DUPLICATE KEY UPDATE id=id;

-- Assign new permissions to admin role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'admin' AND p.name IN (
    'department.view', 'department.create', 'department.edit', 'department.delete',
    'position.view', 'position.create', 'position.edit', 'position.delete'
)
ON DUPLICATE KEY UPDATE role_id=role_id;

-- Migrate data and alter table
ALTER TABLE employees ADD COLUMN position_id INT;



ALTER TABLE employees ADD CONSTRAINT fk_emp_pos FOREIGN KEY (position_id) REFERENCES positions(id) ON DELETE RESTRICT;

ALTER TABLE employees DROP COLUMN department;
ALTER TABLE employees DROP COLUMN position;

-- =========================================================
-- MIGRATION: Add missing ess.view permission
-- =========================================================

INSERT INTO permissions (name, description, module) VALUES
    ('ess.view', 'View Employee Self Service dashboard', 'ESS')
    ON DUPLICATE KEY UPDATE id=id;

-- Assign ess.view to admin role (via the catch-all query below, but also explicitly for the user role)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'admin' AND p.name = 'ess.view'
ON DUPLICATE KEY UPDATE role_id=role_id;

-- Assign ess.view to user role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.name = 'user' AND p.name = 'ess.view'
ON DUPLICATE KEY UPDATE role_id=role_id;

-- =========================================================
-- SEED DATA: Example Departments, Positions, Employees, and Users
-- =========================================================

-- Seed 5 Departments
INSERT IGNORE INTO departments (id, name, description, status) VALUES 
(1, 'Information Technology', 'IT Department', 'Active'),
(2, 'Human Resources', 'HR Department', 'Active'),
(3, 'Finance', 'Finance and Accounting', 'Active'),
(4, 'Marketing', 'Marketing and Sales', 'Active'),
(5, 'Operations', 'Daily Operations and Logistics', 'Active');

-- Seed 10 Positions (Distributed across the 5 departments)
INSERT IGNORE INTO positions (id, department_id, name, description, status) VALUES 
(1, 1, 'Software Engineer', 'Develops and maintains software applications', 'Active'),
(2, 1, 'Systems Administrator', 'Maintains IT infrastructure', 'Active'),
(3, 2, 'HR Manager', 'Oversees HR operations', 'Active'),
(4, 2, 'Recruiter', 'Handles talent acquisition', 'Active'),
(5, 3, 'Chief Financial Officer', 'Heads the finance department', 'Active'),
(6, 3, 'Accountant', 'Manages daily financial records', 'Active'),
(7, 4, 'Marketing Director', 'Directs marketing campaigns', 'Active'),
(8, 4, 'Content Creator', 'Creates promotional materials', 'Active'),
(9, 5, 'Operations Manager', 'Oversees daily operations', 'Active'),
(10, 5, 'Logistics Coordinator', 'Manages supply chain logistics', 'Active');

-- Seed 10 Employees
INSERT IGNORE INTO employees (id, first_name, last_name, email, position_id, salary) VALUES 
(1, 'Aditya', 'Pratama', 'adit@example.com', 1, 8500.00),
(2, 'Fikri', 'Maulana', 'fikri@example.com', 2, 7500.00),
(3, 'Rizky', 'Ramadhan', 'rizky@example.com', 3, 12000.00),
(4, 'Raditya', 'Dika', 'radit@example.com', 4, 6500.00),
(5, 'Budi', 'Santoso', 'budi.s@example.com', 5, 25000.00),
(6, 'Ayu', 'Lestari', 'ayu.l@example.com', 6, 7000.00),
(7, 'Citra', 'Dewi', 'citra.d@example.com', 7, 15000.00),
(8, 'Dimas', 'Anggara', 'dimas.a@example.com', 8, 5500.00),
(9, 'Eka', 'Putra', 'eka.p@example.com', 9, 14000.00),
(10, 'Farah', 'Nabila', 'farah.n@example.com', 10, 6000.00);

-- Seed 10 Users linked to the 10 Employees (password is 'user123')
INSERT IGNORE INTO users (username, password, role, employee_id) VALUES 
('adit', 'user123', 'user', 1),
('fikri', 'user123', 'user', 2),
('rizky', 'user123', 'user', 3),
('radit', 'user123', 'user', 4),
('budis', 'user123', 'user', 5),
('ayul', 'user123', 'user', 6),
('citrad', 'user123', 'user', 7),
('dimasa', 'user123', 'user', 8),
('ekap', 'user123', 'user', 9),
('farahn', 'user123', 'user', 10);

