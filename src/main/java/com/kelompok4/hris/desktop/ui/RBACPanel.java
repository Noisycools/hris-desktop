package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.PermissionDAO;
import com.kelompok4.hris.desktop.dao.RoleDAO;
import com.kelompok4.hris.desktop.models.Permission;
import com.kelompok4.hris.desktop.models.Role;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RBACPanel extends JPanel {

    private User loggedInUser;
    private RoleDAO roleDAO;
    private PermissionDAO permissionDAO;

    private DefaultListModel<Role> roleListModel;
    private JList<Role> roleList;
    private JPanel permissionsPanel;
    private JButton saveButton;
    private JButton addRoleButton;
    private JButton deleteRoleButton;

    private Map<Integer, JCheckBox> permissionCheckBoxes;
    private Role selectedRole;

    public RBACPanel(User user) {
        this.loggedInUser = user;
        this.roleDAO = new RoleDAO();
        this.permissionDAO = new PermissionDAO();
        this.permissionCheckBoxes = new HashMap<>();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadRoles();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("Role-Based Access Control");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.3);
        splitPane.setDividerSize(5);

        splitPane.setLeftComponent(createRolePanel());
        splitPane.setRightComponent(createPermissionPanel());

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createRolePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder(new EmptyBorder(5, 5, 5, 5), "Roles"));

        roleListModel = new DefaultListModel<>();
        roleList = new JList<>(roleListModel);
        roleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roleList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Role role = roleList.getSelectedValue();
                if (role != null) {
                    selectRole(role);
                }
            }
        });
        panel.add(new JScrollPane(roleList), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addRoleButton = new JButton("Add Role");
        addRoleButton.addActionListener(e -> showAddRoleDialog());
        btnPanel.add(addRoleButton);

        deleteRoleButton = new JButton("Delete Role");
        deleteRoleButton.setEnabled(false);
        deleteRoleButton.addActionListener(e -> deleteSelectedRole());
        btnPanel.add(deleteRoleButton);

        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createPermissionPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder(new EmptyBorder(5, 5, 5, 5), "Permissions"));

        permissionsPanel = new JPanel();
        permissionsPanel.setLayout(new BoxLayout(permissionsPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(permissionsPanel);
        panel.add(scrollPane, BorderLayout.CENTER);

        saveButton = new JButton("Save Permissions");
        saveButton.setEnabled(false);
        saveButton.addActionListener(e -> savePermissions());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(saveButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadRoles() {
        roleListModel.clear();
        List<Role> roles = roleDAO.getAllRoles();
        for (Role role : roles) {
            roleListModel.addElement(role);
        }
    }

    private void selectRole(Role role) {
        this.selectedRole = role;
        deleteRoleButton.setEnabled(true);
        saveButton.setEnabled(true);
        loadPermissionsForRole(role);
    }

    private void loadPermissionsForRole(Role role) {
        permissionsPanel.removeAll();
        permissionCheckBoxes.clear();

        List<Permission> allPermissions = permissionDAO.getAllPermissions();
        List<Permission> rolePermissions = roleDAO.getPermissionsForRole(role.getId());

        java.util.Set<Integer> rolePermIds = new java.util.HashSet<>();
        for (Permission p : rolePermissions) {
            rolePermIds.add(p.getId());
        }

        String currentModule = "";
        JPanel modulePanel = null;

        for (Permission perm : allPermissions) {
            if (!perm.getModule().equals(currentModule)) {
                currentModule = perm.getModule();
                modulePanel = new JPanel();
                modulePanel.setLayout(new BoxLayout(modulePanel, BoxLayout.Y_AXIS));
                modulePanel.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createEtchedBorder(), currentModule));
                permissionsPanel.add(modulePanel);
            }

            JCheckBox checkBox = new JCheckBox(perm.getDescription() + " (" + perm.getName() + ")");
            checkBox.setSelected(rolePermIds.contains(perm.getId()));
            modulePanel.add(checkBox);
            permissionCheckBoxes.put(perm.getId(), checkBox);
        }

        permissionsPanel.revalidate();
        permissionsPanel.repaint();
    }

    private void savePermissions() {
        if (selectedRole == null) return;

        List<Integer> selectedIds = new ArrayList<>();
        for (Map.Entry<Integer, JCheckBox> entry : permissionCheckBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                selectedIds.add(entry.getKey());
            }
        }

        roleDAO.setRolePermissions(selectedRole.getId(), selectedIds);
        JOptionPane.showMessageDialog(this, "Permissions saved for role: " + selectedRole.getName(),
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAddRoleDialog() {
        JTextField nameField = new JTextField(20);
        JTextField descField = new JTextField(20);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        formPanel.add(new JLabel("Role Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(descField);

        int result = JOptionPane.showConfirmDialog(this, formPanel, "Add New Role",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Role name is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Role role = new Role(0, name, desc);
            if (roleDAO.addRole(role)) {
                loadRoles();
                roleList.setSelectedValue(role, true);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add role (name may already exist).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedRole() {
        if (selectedRole == null) return;

        String adminRole = "admin";
        if (adminRole.equalsIgnoreCase(selectedRole.getName())) {
            JOptionPane.showMessageDialog(this, "Cannot delete the admin role.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete role '" + selectedRole.getName() + "'?\nUsers with this role may lose access.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (roleDAO.deleteRole(selectedRole.getId())) {
                selectedRole = null;
                deleteRoleButton.setEnabled(false);
                saveButton.setEnabled(false);
                permissionsPanel.removeAll();
                permissionsPanel.revalidate();
                permissionsPanel.repaint();
                loadRoles();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete role.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
