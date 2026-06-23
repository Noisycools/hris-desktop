package com.kelompok4.hris.desktop.models;

public class Payroll {
    private int id;
    private int employeeId;
    private String payPeriod;
    private double basicSalary;
    private double deductions;
    private double netSalary;
    private String employeeName;

    public Payroll() {
    }

    public Payroll(int id, int employeeId, String payPeriod, double basicSalary, double deductions, double netSalary) {
        this.id = id;
        this.employeeId = employeeId;
        this.payPeriod = payPeriod;
        this.basicSalary = basicSalary;
        this.deductions = deductions;
        this.netSalary = netSalary;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getPayPeriod() { return payPeriod; }
    public void setPayPeriod(String payPeriod) { this.payPeriod = payPeriod; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public double getDeductions() { return deductions; }
    public void setDeductions(double deductions) { this.deductions = deductions; }

    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
}
