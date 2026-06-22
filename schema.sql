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
