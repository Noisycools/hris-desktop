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
    private String[] columns = {"ID", "Employee ID", "Pay Period", "Basic Salary", "Deductions", "Net Salary"};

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
        if (rbac.hasPermission(loggedInUser, "payroll.generate")) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            actionPanel.setOpaque(false);
            JButton generateBtn = new JButton("Generate Payroll");
            UIHelper.stylePrimaryButton(generateBtn);
            generateBtn.addActionListener(e -> simulatePayrollGeneration());
            actionPanel.add(generateBtn);
            topPanel.add(actionPanel, BorderLayout.EAST);
        }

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
                    pr.getEmployeeId(),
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
}
