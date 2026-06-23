package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.kelompok4.hris.desktop.ui.components.ModernTablePanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeePanel extends JPanel {

    private User loggedInUser;
    private EmployeeDAO employeeDAO;
    private ModernTablePanel tablePanel;
    private String[] columns = {"ID", "First Name", "Last Name", "Email", "Department", "Position", "Salary"};

    public EmployeePanel(User user) {
        this.loggedInUser = user;
        this.employeeDAO = new EmployeeDAO();

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
        loadEmployeeData();
    }

    private void initComponents() {
        // Top section
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Employee Management");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        RBACManager rbac = RBACManager.getInstance();
        boolean canEdit = rbac.hasPermission(loggedInUser, "employee.edit");
        boolean canDelete = rbac.hasPermission(loggedInUser, "employee.delete");
        boolean canCreate = rbac.hasPermission(loggedInUser, "employee.create");

        ModernTablePanel.ActionColumnHandler handler = null;
        if (canEdit || canDelete) {
            handler = new ModernTablePanel.ActionColumnHandler() {
                @Override
                public void onEdit(Object[] rowData) {
                    if (!canEdit) {
                        JOptionPane.showMessageDialog(EmployeePanel.this, "No permission to edit.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    Employee emp = employeeDAO.getEmployeeById(id);
                    showEmployeeDialog(emp);
                }

                @Override
                public void onDelete(Object[] rowData) {
                    if (!canDelete) {
                        JOptionPane.showMessageDialog(EmployeePanel.this, "No permission to delete.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    int confirm = JOptionPane.showConfirmDialog(EmployeePanel.this, 
                        "Are you sure you want to delete this employee?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (employeeDAO.deleteEmployee(id)) {
                            loadEmployeeData();
                        } else {
                            JOptionPane.showMessageDialog(EmployeePanel.this, "Error deleting employee.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            };
        }

        tablePanel = new ModernTablePanel(handler);
        
        if (canCreate) {
            tablePanel.setAddAction(e -> showEmployeeDialog(null));
        } else {
            tablePanel.setAddButtonVisible(false);
        }

        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadEmployeeData() {
        List<Employee> employees = employeeDAO.getAllEmployees();
        List<Object[]> dataList = new ArrayList<>();

        for (Employee emp : employees) {
            dataList.add(new Object[]{
                    emp.getId(),
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getEmail(),
                    emp.getDepartment(),
                    emp.getPosition(),
                    emp.getSalary()
            });
        }

        tablePanel.setTableData(columns, dataList);

        // Set custom currency renderer for salary column (index 6)
        SwingUtilities.invokeLater(() -> {
            try {
                tablePanel.getTable().getColumnModel().getColumn(6).setCellRenderer(new UIHelper.CurrencyRenderer());
            } catch (Exception ex) {
                // ignore if column not found during layout cycle
            }
        });
    }

    private void showEmployeeDialog(Employee employee) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        EmployeeDialog dialog = new EmployeeDialog((JFrame) parentWindow, employee, employeeDAO);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadEmployeeData();
        }
    }
}
