# HRIS Desktop

A desktop-based **Human Resource Information System** built with Java Swing, featuring employee management, attendance tracking, payroll processing, and a full RBAC (Role-Based Access Control) system.

## Features

- **Dashboard** — Overview with department-wise pie chart and key stats (total employees, active departments, salary expense)
- **Employee Management** — CRUD operations for employee records
- **User Management** — Create and manage system users with role assignment
- **Attendance** — Clock in/out simulation with daily attendance tracking
- **Payroll** — View payslips and generate simulated payroll (5% tax deduction)
- **RBAC Panel** — Admin interface to manage roles, create new roles, and assign granular permissions

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 26 |
| UI | Swing + FlatLaf Look and Feel |
| Charts | JFreeChart |
| Database | MySQL (via JDBC) |
| Build | Maven |

## Prerequisites

- **JDK 26** (or compatible with `--release 26`)
- **Apache Maven**
- **MySQL Server** (running on `localhost:3306`)

## Database Setup

1. Start your MySQL server.
2. Run the schema script to create the database and tables:

```bash
mysql -u root -p < schema.sql
```

This creates:
- `hris_db` database
- `employees`, `users`, `attendance`, `payroll` tables
- RBAC tables: `roles`, `permissions`, `role_permissions`
- Default **admin** user (`admin` / `admin123`)
- Seed permissions and role-permission mappings

> The default `users.role` column (`ENUM('admin','user')`) is kept for backward compatibility. The RBAC system reads permissions from the `role_permissions` join table.

## Configuration

Database credentials are in `src/main/java/com/kelompok4/hris/desktop/database/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/hris_db";
private static final String USER = "root";
private static final String PASSWORD = "";
```

Update these to match your MySQL setup.

## Build and Run

```bash
mvn clean compile exec:java
```

Or build a JAR:

```bash
mvn package
java -jar target/hris-desktop-1.0-SNAPSHOT.jar
```

## Default Accounts

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Admin (full access) |

Add more users via the **Users** panel after logging in as admin.

## RBAC Permissions

The system ships with 14 granular permissions across 5 modules:

| Module | Permission | Admin | User |
|---|---|---|---|
| Dashboard | `dashboard.view` | ✅ | ❌ |
| Employees | `employee.view` | ✅ | ✅ |
| Employees | `employee.create` | ✅ | ❌ |
| Employees | `employee.edit` | ✅ | ❌ |
| Employees | `employee.delete` | ✅ | ❌ |
| Users | `user.view` | ✅ | ❌ |
| Users | `user.create` | ✅ | ❌ |
| Users | `user.edit` | ✅ | ❌ |
| Users | `user.delete` | ✅ | ❌ |
| Attendance | `attendance.view` | ✅ | ✅ |
| Attendance | `attendance.clock` | ✅ | ✅ |
| Payroll | `payroll.view` | ✅ | ✅ |
| Payroll | `payroll.generate` | ✅ | ❌ |
| RBAC | `rbac.manage` | ✅ | ❌ |

Admins can create new roles and customise permission sets via the **RBAC** panel in the sidebar.

## Project Structure

```
src/main/java/com/kelompok4/hris/desktop/
├── HrisDesktop.java          # Entry point
├── database/
│   └── DatabaseConnection.java
├── models/
│   ├── Employee.java
│   ├── User.java
│   ├── Attendance.java
│   ├── Payroll.java
│   ├── Role.java
│   └── Permission.java
├── dao/
│   ├── EmployeeDAO.java
│   ├── UserDAO.java
│   ├── AttendanceDAO.java
│   ├── PayrollDAO.java
│   ├── RoleDAO.java
│   └── PermissionDAO.java
├── service/
│   └── RBACManager.java
└── ui/
    ├── LoginForm.java
    ├── MainFrame.java
    ├── SidebarPanel.java
    ├── DashboardPanel.java
    ├── EmployeePanel.java
    ├── EmployeeDialog.java
    ├── UserManagementPanel.java
    ├── UserDialog.java
    ├── AttendancePanel.java
    ├── PayrollPanel.java
    ├── AdminDashboard.java
    ├── UserDashboard.java
    └── RBACPanel.java
```
