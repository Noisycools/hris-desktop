package com.kelompok4.hris.desktop.models;

import java.sql.Date;
import java.sql.Time;

public class Attendance {
    private int id;
    private int employeeId;
    private Date date;
    private Time timeIn;
    private Time timeOut;
    private String status;

    public Attendance() {
    }

    public Attendance(int id, int employeeId, Date date, Time timeIn, Time timeOut, String status) {
        this.id = id;
        this.employeeId = employeeId;
        this.date = date;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public Time getTimeIn() { return timeIn; }
    public void setTimeIn(Time timeIn) { this.timeIn = timeIn; }

    public Time getTimeOut() { return timeOut; }
    public void setTimeOut(Time timeOut) { this.timeOut = timeOut; }

    private String employeeName;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
}
