package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.dao.UserDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UserDialog extends JDialog {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JComboBox<EmployeeItem> employeeComboBox;

    private UserDAO userDAO;
    private boolean saved = false;

    public UserDialog(JFrame parent, UserDAO userDAO) {
        super(parent, "Add User", true);
        this.userDAO = userDAO;

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(20); gbc.gridx = 1; panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(20); gbc.gridx = 1; panel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Role:"), gbc);
        roleComboBox = new JComboBox<>(new String[]{"user", "admin"});
        gbc.gridx = 1; panel.add(roleComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Link Employee:"), gbc);
        employeeComboBox = new JComboBox<>();
        employeeComboBox.addItem(new EmployeeItem(null, "-- None --"));
        
        EmployeeDAO employeeDAO = new EmployeeDAO();
        List<Employee> employees = employeeDAO.getAllEmployees();
        for (Employee emp : employees) {
            employeeComboBox.addItem(new EmployeeItem(emp.getId(), emp.getFirstName() + " " + emp.getLastName()));
        }
        gbc.gridx = 1; panel.add(employeeComboBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveUser());
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.EAST;
        panel.add(buttonPanel, gbc);

        add(panel);
    }

    private void saveUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = (String) roleComboBox.getSelectedItem();
        EmployeeItem selectedEmp = (EmployeeItem) employeeComboBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User newUser = new User(0, username, password, role, selectedEmp.id);
        if (userDAO.addUser(newUser)) {
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add user (Username might already exist).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }

    // Helper class for ComboBox items
    private static class EmployeeItem {
        Integer id;
        String name;

        public EmployeeItem(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
