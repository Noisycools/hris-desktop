package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.AttendanceDAO;
import com.kelompok4.hris.desktop.models.Attendance;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.kelompok4.hris.desktop.ui.components.ModernTablePanel;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendancePanel extends JPanel {

    private User loggedInUser;
    private AttendanceDAO attendanceDAO;
    private ModernTablePanel tablePanel;
    private String[] columns = {"ID", "Employee Name", "Date", "Time In", "Time Out", "Status"};

    public AttendancePanel(User user) {
        this.loggedInUser = user;
        this.attendanceDAO = new AttendanceDAO();

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
        loadAttendanceData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Time and Attendance");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Simple Clock In / Out simulation for Employees
        if (loggedInUser.getEmployeeId() != null) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            actionPanel.setOpaque(false);
            
            JButton clockInBtn = new JButton("Clock In");
            UIHelper.stylePrimaryButton(clockInBtn);
            clockInBtn.addActionListener(e -> handleClockIn());
            actionPanel.add(clockInBtn);

            JButton clockOutBtn = new JButton("Clock Out");
            UIHelper.styleSecondaryButton(clockOutBtn);
            clockOutBtn.addActionListener(e -> handleClockOut());
            actionPanel.add(clockOutBtn);

            topPanel.add(actionPanel, BorderLayout.EAST);
        }
        
        add(topPanel, BorderLayout.NORTH);

        tablePanel = new ModernTablePanel(null); // No edit/delete actions
        tablePanel.setAddButtonVisible(false); // Hide the default Add New button
        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadAttendanceData() {
        List<Attendance> records;

        RBACManager rbac = RBACManager.getInstance();
        if (!rbac.hasPermission(loggedInUser, "attendance.view")) {
            return;
        }

        if (rbac.hasPermission(loggedInUser, "employee.view") || "admin".equalsIgnoreCase(loggedInUser.getRole())) {
            records = attendanceDAO.getAllAttendance();
        } else if (loggedInUser.getEmployeeId() != null) {
            records = attendanceDAO.getAttendanceByEmployeeId(loggedInUser.getEmployeeId());
        } else {
            return;
        }

        List<Object[]> dataList = new ArrayList<>();
        for (Attendance att : records) {
            dataList.add(new Object[]{
                    att.getId(),
                    att.getEmployeeName() != null ? att.getEmployeeName() : att.getEmployeeId(),
                    att.getDate(),
                    att.getTimeIn(),
                    att.getTimeOut() == null ? "Not Clocked Out" : att.getTimeOut(),
                    att.getStatus()
            });
        }

        tablePanel.setTableData(columns, dataList);

        // Set custom badge renderer for Status column (index 5)
        SwingUtilities.invokeLater(() -> {
            try {
                tablePanel.getTable().getColumnModel().getColumn(5).setCellRenderer(new UIHelper.BadgeRenderer());
            } catch (Exception ex) {
                // ignore
            }
        });
    }

    private void handleClockIn() {
        Date today = Date.valueOf(LocalDate.now());
        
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
            JOptionPane.showMessageDialog(this, "Clocked in successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadAttendanceData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to clock in.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleClockOut() {
        Date today = Date.valueOf(LocalDate.now());
        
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
            JOptionPane.showMessageDialog(this, "Clocked out successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadAttendanceData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to clock out.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
