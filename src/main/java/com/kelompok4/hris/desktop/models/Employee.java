package com.kelompok4.hris.desktop.models;

public class Employee {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private int positionId;
    private int departmentId; // Transient field
    private String department; // Transient field for display
    private String position; // Transient field for display
    private double salary;

    public Employee() {
    }

    public Employee(int id, String firstName, String lastName, String email, int positionId, int departmentId, String department, String position, double salary) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.positionId = positionId;
        this.departmentId = departmentId;
        this.department = department;
        this.position = position;
        this.salary = salary;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getPositionId() { return positionId; }
    public void setPositionId(int positionId) { this.positionId = positionId; }

    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
