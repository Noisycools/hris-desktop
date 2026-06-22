package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.AttendanceDAO;
import com.kelompok4.hris.desktop.dao.PayrollDAO;
import com.kelompok4.hris.desktop.models.Attendance;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.Payroll;
import com.kelompok4.hris.desktop.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Comparator;
import java.util.List;

public class EmployeeSelfServicePanel extends JPanel {

    private final User loggedInUser;
    private final AttendanceDAO attendanceDAO;
    private final PayrollDAO payrollDAO;

    private JLabel employeeNameValue;
    private JLabel employeeEmailValue;
    private JLabel employeeDepartmentValue;
    private JLabel employeePositionValue;
    private JLabel employeeSalaryValue;
    private JLabel attendanceCountValue;
    private JLabel presentCountValue;
    private JLabel leaveCountValue;
    private JLabel latestPayrollValue;
    private JLabel latestPayrollPeriodValue;
    private DefaultTableModel attendanceTableModel;

    public EmployeeSelfServicePanel(User user) {
        this.loggedInUser = user;
        this.attendanceDAO = new AttendanceDAO();
        this.payrollDAO = new PayrollDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Employee Self Service");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadData());
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.add(refreshButton);
        topPanel.add(actionPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        attendanceCountValue = new JLabel("0");
        presentCountValue = new JLabel("0");
        leaveCountValue = new JLabel("0");
        latestPayrollValue = new JLabel("-");
        latestPayrollPeriodValue = new JLabel("No payroll records");

        JPanel summaryPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        summaryPanel.add(createStatCard("Attendance Records", attendanceCountValue));
        summaryPanel.add(createStatCard("Present Days", presentCountValue));
        summaryPanel.add(createStatCard("Leave Days", leaveCountValue));
        summaryPanel.add(createPayrollCard());

        JPanel profilePanel = createProfilePanel();

        JPanel topContentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        topContentPanel.add(summaryPanel);
        topContentPanel.add(profilePanel);

        centerPanel.add(topContentPanel, BorderLayout.NORTH);
        centerPanel.add(createAttendancePanel(), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("My Profile"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        employeeNameValue = new JLabel("-");
        employeeEmailValue = new JLabel("-");
        employeeDepartmentValue = new JLabel("-");
        employeePositionValue = new JLabel("-");
        employeeSalaryValue = new JLabel("-");

        addProfileRow(panel, gbc, 0, "Name", employeeNameValue);
        addProfileRow(panel, gbc, 1, "Email", employeeEmailValue);
        addProfileRow(panel, gbc, 2, "Department", employeeDepartmentValue);
        addProfileRow(panel, gbc, 3, "Position", employeePositionValue);
        addProfileRow(panel, gbc, 4, "Salary", employeeSalaryValue);

        return panel;
    }

    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Recent Attendance"));

        String[] columns = {"Date", "Time In", "Time Out", "Status"};
        attendanceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable attendanceTable = new JTable(attendanceTableModel);
        panel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }

    private JPanel createPayrollCard() {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel labelPanel = new JPanel(new GridLayout(2, 1));
        labelPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Latest Payroll");
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        latestPayrollValue.setFont(new Font("Arial", Font.BOLD, 22));
        latestPayrollPeriodValue.setForeground(Color.GRAY);

        labelPanel.add(titleLabel);
        labelPanel.add(latestPayrollValue);

        card.add(labelPanel);
        card.add(latestPayrollPeriodValue);
        return card;
    }

    private void addProfileRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JLabel valueLabel) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(labelText + ":"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(valueLabel, gbc);
    }

    private void loadData() {
        Employee employee = loggedInUser.getEmployee();

        if (employee == null) {
            loadEmptyState();
            return;
        }

        employeeNameValue.setText(employee.getFirstName() + " " + employee.getLastName());
        employeeEmailValue.setText(employee.getEmail());
        employeeDepartmentValue.setText(employee.getDepartment() == null || employee.getDepartment().isEmpty() ? "-" : employee.getDepartment());
        employeePositionValue.setText(employee.getPosition() == null || employee.getPosition().isEmpty() ? "-" : employee.getPosition());
        employeeSalaryValue.setText(String.format("$%.2f", employee.getSalary()));

        List<Attendance> attendances = attendanceDAO.getAttendanceByEmployeeId(employee.getId());
        List<Payroll> payrolls = payrollDAO.getPayrollByEmployeeId(employee.getId());

        attendanceTableModel.setRowCount(0);
        attendances.stream()
                .sorted(Comparator.comparing(Attendance::getDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(5)
                .forEach(attendance -> attendanceTableModel.addRow(new Object[]{
                        attendance.getDate(),
                        attendance.getTimeIn(),
                        attendance.getTimeOut() == null ? "Not clocked out" : attendance.getTimeOut(),
                        attendance.getStatus()
                }));

        long presentCount = attendances.stream()
                .filter(attendance -> "Present".equalsIgnoreCase(attendance.getStatus()))
                .count();
        long leaveCount = attendances.stream()
                .filter(attendance -> "Leave".equalsIgnoreCase(attendance.getStatus()))
                .count();

        attendanceCountValue.setText(String.valueOf(attendances.size()));
        presentCountValue.setText(String.valueOf(presentCount));
        leaveCountValue.setText(String.valueOf(leaveCount));

        Payroll latestPayroll = payrolls.stream()
                .max(Comparator.comparingInt(Payroll::getId))
                .orElse(null);

        if (latestPayroll != null) {
            latestPayrollValue.setText(String.format("$%.2f", latestPayroll.getNetSalary()));
            latestPayrollPeriodValue.setText(latestPayroll.getPayPeriod());
        } else {
            latestPayrollValue.setText("-");
            latestPayrollPeriodValue.setText("No payroll records");
        }
    }

    private void loadEmptyState() {
        employeeNameValue.setText("No linked employee");
        employeeEmailValue.setText("-");
        employeeDepartmentValue.setText("-");
        employeePositionValue.setText("-");
        employeeSalaryValue.setText("-");

        attendanceTableModel.setRowCount(0);
        attendanceCountValue.setText("0");
        presentCountValue.setText("0");
        leaveCountValue.setText("0");
        latestPayrollValue.setText("-");
        latestPayrollPeriodValue.setText("No payroll records");
    }
}
