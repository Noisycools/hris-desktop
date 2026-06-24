package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.UserDAO;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.kelompok4.hris.desktop.ui.components.ModernTablePanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class UserManagementPanel extends JPanel {

    private User loggedInUser;
    private UserDAO userDAO;
    private ModernTablePanel tablePanel;
    private String[] columns = {"ID", "Username", "Role", "Linked Employee ID"};

    public UserManagementPanel(User user) {
        this.loggedInUser = user;
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
        loadUserData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        RBACManager rbac = RBACManager.getInstance();
        boolean canCreate = rbac.hasPermission(loggedInUser, "user.create");
        boolean canEdit = rbac.hasPermission(loggedInUser, "user.edit");
        boolean canDelete = rbac.hasPermission(loggedInUser, "user.delete");
        
        ModernTablePanel.ActionColumnHandler handler = null;
        if (canEdit || canDelete) {
            handler = new ModernTablePanel.ActionColumnHandler() {
                @Override
                public void onEdit(Object[] rowData) {
                    if (!canEdit) {
                        JOptionPane.showMessageDialog(UserManagementPanel.this, "No permission to edit.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int userId = (int) rowData[0];
                    User user = userDAO.getUserById(userId);
                    if (user == null) {
                        JOptionPane.showMessageDialog(UserManagementPanel.this, "User not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Window parentWindow = SwingUtilities.getWindowAncestor(UserManagementPanel.this);
                    UserDialog dialog = new UserDialog((JFrame) parentWindow, userDAO, user);
                    dialog.setVisible(true);
                    if (dialog.isSaved()) {
                        loadUserData();
                    }
                }

                @Override
                public void onDelete(Object[] rowData) {
                    if (!canDelete) {
                        JOptionPane.showMessageDialog(UserManagementPanel.this, "No permission to delete.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    if (id == loggedInUser.getId()) {
                        JOptionPane.showMessageDialog(UserManagementPanel.this, "Cannot delete your own account.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    int confirm = JOptionPane.showConfirmDialog(UserManagementPanel.this, 
                        "Are you sure you want to delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (userDAO.deleteUser(id)) {
                            loadUserData();
                        } else {
                            JOptionPane.showMessageDialog(UserManagementPanel.this, "Failed to delete user.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            };
        }

        tablePanel = new ModernTablePanel(handler);
        
        if (canCreate) {
            tablePanel.setAddAction(e -> showUserDialog());
        } else {
            tablePanel.setAddButtonVisible(false);
        }

        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadUserData() {
        List<User> users = userDAO.getAllUsers();
        List<Object[]> dataList = new ArrayList<>();

        for (User u : users) {
            dataList.add(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getRole(),
                    u.getEmployeeId() != null ? u.getEmployeeId() : "None"
            });
        }
        
        tablePanel.setTableData(columns, dataList);
    }

    private void showUserDialog() {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        UserDialog dialog = new UserDialog((JFrame) parentWindow, userDAO);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadUserData();
        }
    }
}
