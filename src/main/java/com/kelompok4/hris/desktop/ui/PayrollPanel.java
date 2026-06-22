package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.PayrollDAO;
import com.kelompok4.hris.desktop.models.Payroll;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PayrollPanel extends JPanel {

    private User loggedInUser;
    private JTable payrollTable;
    private DefaultTableModel tableModel;
    private PayrollDAO payrollDAO;

    public PayrollPanel(User user) {
        this.loggedInUser = user;
        this.payrollDAO = new PayrollDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadPayrollData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Payroll Details");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);

        RBACManager rbac = RBACManager.getInstance();
        if (rbac.hasPermission(loggedInUser, "payroll.generate")) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton generateBtn = new JButton("Generate Payroll (Simulation)");
            generateBtn.addActionListener(e -> simulatePayrollGeneration());
            actionPanel.add(generateBtn);
            topPanel.add(actionPanel, BorderLayout.EAST);
        }

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Employee ID", "Pay Period", "Basic Salary", "Deductions", "Net Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        payrollTable = new JTable(tableModel);
        add(new JScrollPane(payrollTable), BorderLayout.CENTER);
    }

    private void loadPayrollData() {
        tableModel.setRowCount(0);
        List<Payroll> records;

        RBACManager rbac = RBACManager.getInstance();
        if (!rbac.hasPermission(loggedInUser, "payroll.view")) {
            return;
        }

        // Admin-like roles see all; regular users see only their own
        if (rbac.hasPermission(loggedInUser, "employee.view") || "admin".equalsIgnoreCase(loggedInUser.getRole())) {
            records = payrollDAO.getAllPayroll();
        } else if (loggedInUser.getEmployeeId() != null) {
            records = payrollDAO.getPayrollByEmployeeId(loggedInUser.getEmployeeId());
        } else {
            return;
        }

        for (Payroll pr : records) {
            tableModel.addRow(new Object[]{
                    pr.getId(),
                    pr.getEmployeeId(),
                    pr.getPayPeriod(),
                    String.format("$%.2f", pr.getBasicSalary()),
                    String.format("$%.2f", pr.getDeductions()),
                    String.format("$%.2f", pr.getNetSalary())
            });
        }
    }

    private void simulatePayrollGeneration() {
        int confirm = JOptionPane.showConfirmDialog(this, "Generate payroll for all employees for the current month?", "Confirm Payroll Generation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        com.kelompok4.hris.desktop.dao.EmployeeDAO employeeDAO = new com.kelompok4.hris.desktop.dao.EmployeeDAO();
        List<com.kelompok4.hris.desktop.models.Employee> employees = employeeDAO.getAllEmployees();
        
        String currentPeriod = java.time.YearMonth.now().toString(); // e.g., "2023-10"
        int successCount = 0;

        for (com.kelompok4.hris.desktop.models.Employee emp : employees) {
            double basicSalary = emp.getSalary();
            // Simple logic: 5% tax deduction
            double deductions = basicSalary * 0.05; 
            double netSalary = basicSalary - deductions;

            Payroll pr = new Payroll();
            pr.setEmployeeId(emp.getId());
            pr.setPayPeriod(currentPeriod);
            pr.setBasicSalary(basicSalary);
            pr.setDeductions(deductions);
            pr.setNetSalary(netSalary);

            if (payrollDAO.addPayroll(pr)) {
                successCount++;
            }
        }

        JOptionPane.showMessageDialog(this, "Payroll generation complete! Generated " + successCount + " records.");
        loadPayrollData();
    }
}
