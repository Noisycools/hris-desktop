package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.DepartmentDAO;
import com.kelompok4.hris.desktop.models.Department;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.kelompok4.hris.desktop.ui.components.ModernTablePanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentPanel extends JPanel {

    private User loggedInUser;
    private DepartmentDAO departmentDAO;
    private ModernTablePanel tablePanel;
    private String[] columns = {"ID", "Name", "Description", "Status"};

    public DepartmentPanel(User user) {
        this.loggedInUser = user;
        this.departmentDAO = new DepartmentDAO();

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Department Master Data");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        RBACManager rbac = RBACManager.getInstance();
        boolean canEdit = rbac.hasPermission(loggedInUser, "department.edit");
        boolean canDelete = rbac.hasPermission(loggedInUser, "department.delete");
        boolean canCreate = rbac.hasPermission(loggedInUser, "department.create");

        ModernTablePanel.ActionColumnHandler handler = null;
        if (canEdit || canDelete) {
            handler = new ModernTablePanel.ActionColumnHandler() {
                @Override
                public void onEdit(Object[] rowData) {
                    if (!canEdit) {
                        JOptionPane.showMessageDialog(DepartmentPanel.this, "No permission to edit.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    Department dept = departmentDAO.getDepartmentById(id);
                    showDialog(dept);
                }

                @Override
                public void onDelete(Object[] rowData) {
                    if (!canDelete) {
                        JOptionPane.showMessageDialog(DepartmentPanel.this, "No permission to delete.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    int confirm = JOptionPane.showConfirmDialog(DepartmentPanel.this, 
                        "Are you sure you want to delete this department?\nPositions inside it might prevent deletion.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (departmentDAO.deleteDepartment(id)) {
                            loadData();
                        } else {
                            JOptionPane.showMessageDialog(DepartmentPanel.this, "Cannot delete department. It may have positions assigned.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            };
        }

        tablePanel = new ModernTablePanel(handler);
        
        if (canCreate) {
            tablePanel.setAddAction(e -> showDialog(null));
        } else {
            tablePanel.setAddButtonVisible(false);
        }

        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadData() {
        List<Department> list = departmentDAO.getAllDepartments();
        List<Object[]> dataList = new ArrayList<>();

        for (Department d : list) {
            dataList.add(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getDescription(),
                    d.getStatus()
            });
        }

        tablePanel.setTableData(columns, dataList);

        SwingUtilities.invokeLater(() -> {
            try {
                // Apply BadgeRenderer to Status column (index 3)
                tablePanel.getTable().getColumnModel().getColumn(3).setCellRenderer(new UIHelper.BadgeRenderer());
            } catch (Exception ex) {
            }
        });
    }

    private void showDialog(Department dept) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        DepartmentDialog dialog = new DepartmentDialog((JFrame) parentWindow, dept, departmentDAO);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
        }
    }
}
