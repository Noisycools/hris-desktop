package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.PayrollDAO;
import com.kelompok4.hris.desktop.models.Payroll;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.kelompok4.hris.desktop.ui.components.ModernTablePanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollPanel extends JPanel {

    private User loggedInUser;
    private PayrollDAO payrollDAO;
    private ModernTablePanel tablePanel;
    private String[] columns = {"ID", "Employee Name", "Pay Period", "Basic Salary", "Deductions", "Net Salary"};

    public PayrollPanel(User user) {
        this.loggedInUser = user;
        this.payrollDAO = new PayrollDAO();

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
        loadPayrollData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Payroll Details");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        topPanel.add(titleLabel, BorderLayout.WEST);

        RBACManager rbac = RBACManager.getInstance();
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton exportBtn = new JButton("Export Excel");
        UIHelper.styleSecondaryButton(exportBtn);
        exportBtn.addActionListener(e -> exportToExcel());
        actionPanel.add(exportBtn);

        JButton printBtn = new JButton("Print / PDF");
        UIHelper.styleSecondaryButton(printBtn);
        printBtn.addActionListener(e -> printPayroll());
        actionPanel.add(printBtn);

        if (rbac.hasPermission(loggedInUser, "payroll.generate")) {
            JButton generateBtn = new JButton("Generate Payroll");
            UIHelper.stylePrimaryButton(generateBtn);
            generateBtn.addActionListener(e -> simulatePayrollGeneration());
            actionPanel.add(generateBtn);
        }
        topPanel.add(actionPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        tablePanel = new ModernTablePanel(null);
        tablePanel.setAddButtonVisible(false); // Action handled manually above
        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadPayrollData() {
        List<Payroll> records;

        RBACManager rbac = RBACManager.getInstance();
        if (!rbac.hasPermission(loggedInUser, "payroll.view")) {
            return;
        }

        if (rbac.hasPermission(loggedInUser, "employee.view") || "admin".equalsIgnoreCase(loggedInUser.getRole())) {
            records = payrollDAO.getAllPayroll();
        } else if (loggedInUser.getEmployeeId() != null) {
            records = payrollDAO.getPayrollByEmployeeId(loggedInUser.getEmployeeId());
        } else {
            return;
        }

        List<Object[]> dataList = new ArrayList<>();
        for (Payroll pr : records) {
            dataList.add(new Object[]{
                    pr.getId(),
                    pr.getEmployeeName() != null ? pr.getEmployeeName() : pr.getEmployeeId(),
                    pr.getPayPeriod(),
                    pr.getBasicSalary(),
                    pr.getDeductions(),
                    pr.getNetSalary()
            });
        }

        tablePanel.setTableData(columns, dataList);

        // Set custom currency renderer for salary columns (3, 4, 5)
        SwingUtilities.invokeLater(() -> {
            try {
                UIHelper.CurrencyRenderer renderer = new UIHelper.CurrencyRenderer();
                tablePanel.getTable().getColumnModel().getColumn(3).setCellRenderer(renderer);
                tablePanel.getTable().getColumnModel().getColumn(4).setCellRenderer(renderer);
                tablePanel.getTable().getColumnModel().getColumn(5).setCellRenderer(renderer);
            } catch (Exception ex) {
                // ignore
            }
        });
    }

    private void simulatePayrollGeneration() {
        int confirm = JOptionPane.showConfirmDialog(this, "Generate payroll for all employees for the current month?", "Confirm Payroll Generation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        com.kelompok4.hris.desktop.dao.EmployeeDAO employeeDAO = new com.kelompok4.hris.desktop.dao.EmployeeDAO();
        List<com.kelompok4.hris.desktop.models.Employee> employees = employeeDAO.getAllEmployees();
        
        String currentPeriod = java.time.YearMonth.now().toString(); 
        int successCount = 0;

        for (com.kelompok4.hris.desktop.models.Employee emp : employees) {
            double basicSalary = emp.getSalary();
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

        JOptionPane.showMessageDialog(this, "Payroll generation complete! Generated " + successCount + " records.", "Success", JOptionPane.INFORMATION_MESSAGE);
        loadPayrollData();
    }

    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save as Excel (CSV)");
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            try (java.io.FileWriter fw = new java.io.FileWriter(filePath)) {
                JTable table = tablePanel.getTable();
                // Write headers
                for (int i = 0; i < table.getColumnCount(); i++) {
                    fw.write(table.getColumnName(i) + (i == table.getColumnCount() - 1 ? "" : ","));
                }
                fw.write("\n");
                // Write data
                for (int i = 0; i < table.getRowCount(); i++) {
                    for (int j = 0; j < table.getColumnCount(); j++) {
                        Object val = table.getValueAt(i, j);
                        String cell = val != null ? val.toString().replace(",", "") : ""; // Prevent CSV breaking
                        fw.write(cell + (j == table.getColumnCount() - 1 ? "" : ","));
                    }
                    fw.write("\n");
                }
                JOptionPane.showMessageDialog(this, "Exported successfully to " + filePath, "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to export: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void printPayroll() {
        try {
            java.text.MessageFormat header = new java.text.MessageFormat("Payroll Details Report");
            java.text.MessageFormat footer = new java.text.MessageFormat("Page {0}");
            boolean complete = tablePanel.getTable().print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (complete) {
                JOptionPane.showMessageDialog(this, "Printed successfully.", "Print Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (java.awt.print.PrinterException pe) {
            JOptionPane.showMessageDialog(this, "Print failed: " + pe.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
