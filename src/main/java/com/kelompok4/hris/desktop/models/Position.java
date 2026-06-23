package com.kelompok4.hris.desktop.models;

public class Position {
    private int id;
    private int departmentId;
    private String name;
    private String description;
    private String status;
    private String departmentName; // Transient field for display

    public Position() {
    }

    public Position(int id, int departmentId, String name, String description, String status, String departmentName) {
        this.id = id;
        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
        this.status = status;
        this.departmentName = departmentName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    @Override
    public String toString() {
        return name;
    }
}
