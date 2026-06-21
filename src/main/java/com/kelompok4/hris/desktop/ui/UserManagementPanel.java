package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.UserDAO;
import com.kelompok4.hris.desktop.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementPanel extends JPanel {

    private User loggedInUser;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private UserDAO userDAO;

    public UserManagementPanel(User user) {
        this.loggedInUser = user;
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadUserData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Username", "Role", "Linked Employee ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(userTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("Add User");
        addButton.addActionListener(e -> showUserDialog());
        bottomPanel.add(addButton);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadUserData() {
        tableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();

        for (User u : users) {
            tableModel.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getRole(),
                    u.getEmployeeId() != null ? u.getEmployeeId() : "None"
            });
        }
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
