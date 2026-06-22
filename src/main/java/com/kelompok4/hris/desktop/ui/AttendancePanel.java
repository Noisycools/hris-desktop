package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.AttendanceDAO;
import com.kelompok4.hris.desktop.models.Attendance;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendancePanel extends JPanel {

    private User loggedInUser;
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private AttendanceDAO attendanceDAO;

    public AttendancePanel(User user) {
        this.loggedInUser = user;
        this.attendanceDAO = new AttendanceDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadAttendanceData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Time and Attendance");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Simple Clock In / Out simulation for Employees
        if (loggedInUser.getEmployeeId() != null) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            
            JButton clockInBtn = new JButton("Clock In");
            clockInBtn.addActionListener(e -> handleClockIn());
            actionPanel.add(clockInBtn);

            JButton clockOutBtn = new JButton("Clock Out");
            clockOutBtn.addActionListener(e -> handleClockOut());
            actionPanel.add(clockOutBtn);

            topPanel.add(actionPanel, BorderLayout.EAST);
        }
        
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Employee ID", "Date", "Time In", "Time Out", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        attendanceTable = new JTable(tableModel);
        add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
    }

    private void loadAttendanceData() {
        tableModel.setRowCount(0);
        List<Attendance> records;

        RBACManager rbac = RBACManager.getInstance();
        if (!rbac.hasPermission(loggedInUser, "attendance.view")) {
            return;
        }

        // Admin-like roles see all; regular users see only their own
        if (rbac.hasPermission(loggedInUser, "employee.view") || "admin".equalsIgnoreCase(loggedInUser.getRole())) {
            records = attendanceDAO.getAllAttendance();
        } else if (loggedInUser.getEmployeeId() != null) {
            records = attendanceDAO.getAttendanceByEmployeeId(loggedInUser.getEmployeeId());
        } else {
            return;
        }

        for (Attendance att : records) {
            tableModel.addRow(new Object[]{
                    att.getId(),
                    att.getEmployeeId(),
                    att.getDate(),
                    att.getTimeIn(),
                    att.getTimeOut() == null ? "Not Clocked Out" : att.getTimeOut(),
                    att.getStatus()
            });
        }
    }

    private void handleClockIn() {
        Date today = Date.valueOf(LocalDate.now());
        
        // Check if already clocked in today
        List<Attendance> records = attendanceDAO.getAttendanceByEmployeeId(loggedInUser.getEmployeeId());
        for (Attendance att : records) {
            if (att.getDate().toString().equals(today.toString())) {
                JOptionPane.showMessageDialog(this, "You have already clocked in today.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }

        Attendance att = new Attendance();
        att.setEmployeeId(loggedInUser.getEmployeeId());
        att.setDate(today);
        att.setTimeIn(Time.valueOf(LocalTime.now()));
        att.setStatus("Present");
        
        if (attendanceDAO.addAttendance(att)) {
            JOptionPane.showMessageDialog(this, "Clocked in successfully!");
            loadAttendanceData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to clock in.");
        }
    }

    private void handleClockOut() {
        Date today = Date.valueOf(LocalDate.now());
        
        // Find today's record
        List<Attendance> records = attendanceDAO.getAttendanceByEmployeeId(loggedInUser.getEmployeeId());
        Attendance todaysRecord = null;
        for (Attendance att : records) {
            if (att.getDate().toString().equals(today.toString())) {
                todaysRecord = att;
                break;
            }
        }

        if (todaysRecord == null) {
            JOptionPane.showMessageDialog(this, "You haven't clocked in today yet.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (todaysRecord.getTimeOut() != null) {
            JOptionPane.showMessageDialog(this, "You have already clocked out today.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        todaysRecord.setTimeOut(Time.valueOf(LocalTime.now()));
        if (attendanceDAO.updateAttendance(todaysRecord)) {
            JOptionPane.showMessageDialog(this, "Clocked out successfully!");
            loadAttendanceData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to clock out.");
        }
    }
}
