package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.dao.UserDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

public class UserDialog extends JDialog {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JComboBox<EmployeeItem> employeeComboBox;
    
    private JLabel usernameError;
    private JLabel passwordError;
    private JLabel passwordHint;

    private UserDAO userDAO;
    private User editUser;
    private boolean saved = false;

    public UserDialog(JFrame parent, UserDAO userDAO) {
        this(parent, userDAO, null);
    }

    public UserDialog(JFrame parent, UserDAO userDAO, User user) {
        super(parent, user != null ? "Edit User" : "Add User", true);
        this.userDAO = userDAO;
        this.editUser = user;

        setSize(450, 520);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.COLOR_BACKGROUND);

        initComponents();
        if (editUser != null) {
            populateFields();
        }
    }

    private void populateFields() {
        usernameField.setText(editUser.getUsername());
        roleComboBox.setSelectedItem(editUser.getRole());
        if (editUser.getEmployeeId() != null) {
            for (int i = 0; i < employeeComboBox.getItemCount(); i++) {
                EmployeeItem item = employeeComboBox.getItemAt(i);
                if (item.id != null && item.id.equals(editUser.getEmployeeId())) {
                    employeeComboBox.setSelectedIndex(i);
                    break;
                }
            }
        }
        passwordHint.setVisible(true);
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Leave blank to keep current");
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.COLOR_BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel titleLabel = new JLabel(editUser != null ? "Edit User Account" : "New User Account");
        titleLabel.setFont(UIHelper.FONT_H2);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = UIHelper.createCardPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 2, 10);
        gbc.weightx = 1.0;

        int row = 0;
        
        // Username
        usernameField = new JTextField(20);
        usernameError = createErrorLabel();
        addFormField(formPanel, gbc, row++, "Username *", "Enter username", usernameField, usernameError);

        // Password
        passwordField = new JPasswordField(20);
        passwordError = createErrorLabel();
        passwordHint = new JLabel("Leave blank to keep current password");
        passwordHint.setFont(UIHelper.FONT_SMALL);
        passwordHint.setForeground(UIHelper.COLOR_TEXT_SECONDARY);
        passwordHint.setVisible(false);
        addFormField(formPanel, gbc, row++, editUser != null ? "Password" : "Password *",
                     editUser != null ? "Leave blank to keep current" : "Enter password",
                     passwordField, passwordError, passwordHint);

        // Role
        roleComboBox = new JComboBox<>(new String[]{"user", "admin"});
        addComboBoxField(formPanel, gbc, row++, "Role", roleComboBox);

        // Linked Employee
        employeeComboBox = new JComboBox<>();
        employeeComboBox.addItem(new EmployeeItem(null, "-- None --"));
        EmployeeDAO employeeDAO = new EmployeeDAO();
        List<Employee> employees = employeeDAO.getAllEmployees();
        for (Employee emp : employees) {
            employeeComboBox.addItem(new EmployeeItem(emp.getId(), emp.getFirstName() + " " + emp.getLastName()));
        }
        addComboBoxField(formPanel, gbc, row++, "Link Employee", employeeComboBox);
        
        setupLiveValidation();

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton cancelButton = new JButton("Cancel");
        UIHelper.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        JButton saveButton = new JButton(editUser != null ? "Update User" : "Save User");
        UIHelper.stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> saveUser());
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }
    
    private JLabel createErrorLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setForeground(UIHelper.COLOR_DANGER);
        lbl.setFont(UIHelper.FONT_SMALL);
        lbl.setVisible(false);
        return lbl;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, String placeholder, JTextField field, JLabel errorLabel) {
        addFormField(panel, gbc, row, labelText, placeholder, field, errorLabel, null);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, String placeholder, JTextField field, JLabel errorLabel, JLabel hint) {
        gbc.gridx = 0; 
        gbc.gridy = row * 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        JLabel label = new JLabel(labelText);
        label.setFont(UIHelper.FONT_BODY);
        label.setForeground(UIHelper.COLOR_TEXT_MAIN);
        panel.add(label, gbc);

        gbc.gridx = 1; 
        gbc.weightx = 0.7;
        field.setFont(UIHelper.FONT_BODY);
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 5, 10, 5, 10;");
        panel.add(field, gbc);

        int totalBelow = (errorLabel != null ? 1 : 0) + (hint != null ? 1 : 0);
        if (totalBelow > 0) {
            gbc.gridx = 1;
            gbc.gridy = row * 2 + 1;
            gbc.gridwidth = 1;
            gbc.insets = new Insets(0, 10, 1, 10);
            if (hint != null) {
                panel.add(hint, gbc);
                gbc.gridy++;
            }
            if (errorLabel != null) {
                gbc.insets = new Insets(0, 10, 8, 10);
                panel.add(errorLabel, gbc);
            }
            gbc.insets = new Insets(8, 10, 2, 10);
        }
    }
    
    private void addComboBoxField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComboBox<?> comboBox) {
        gbc.gridx = 0; 
        gbc.gridy = row * 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        JLabel label = new JLabel(labelText);
        label.setFont(UIHelper.FONT_BODY);
        label.setForeground(UIHelper.COLOR_TEXT_MAIN);
        panel.add(label, gbc);

        gbc.gridx = 1; 
        gbc.weightx = 0.7;
        comboBox.setFont(UIHelper.FONT_BODY);
        panel.add(comboBox, gbc);
    }
    
    private void setupLiveValidation() {
        DocumentListener validator = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validateFields(); }
            public void removeUpdate(DocumentEvent e) { validateFields(); }
            public void changedUpdate(DocumentEvent e) { validateFields(); }
        };
        usernameField.getDocument().addDocumentListener(validator);
        passwordField.getDocument().addDocumentListener(validator);
    }
    
    private boolean validateFields() {
        boolean isValid = true;
        
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            showError(usernameField, usernameError, "Username is required.");
            isValid = false;
        } else if (username.length() < 3) {
            showError(usernameField, usernameError, "Username must be at least 3 characters.");
            isValid = false;
        } else if (!Pattern.matches("^[a-zA-Z0-9_]+$", username)) {
            showError(usernameField, usernameError, "Username can only contain letters, numbers, and underscores.");
            isValid = false;
        } else {
            clearError(usernameField, usernameError);
        }

        String password = new String(passwordField.getPassword());
        if (editUser == null) {
            if (password.isEmpty()) {
                showError(passwordField, passwordError, "Password is required.");
                isValid = false;
            } else if (password.length() < 4) {
                showError(passwordField, passwordError, "Password must be at least 4 characters.");
                isValid = false;
            } else {
                clearError(passwordField, passwordError);
            }
        } else {
            if (!password.isEmpty() && password.length() < 4) {
                showError(passwordField, passwordError, "Password must be at least 4 characters.");
                isValid = false;
            } else {
                clearError(passwordField, passwordError);
            }
        }
        
        return isValid;
    }
    
    private void showError(JTextField field, JLabel errorLabel, String message) {
        field.putClientProperty(FlatClientProperties.OUTLINE, "error");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
    
    private void clearError(JTextField field, JLabel errorLabel) {
        field.putClientProperty(FlatClientProperties.OUTLINE, null);
        errorLabel.setVisible(false);
    }

    private void saveUser() {
        if (!validateFields()) {
            return;
        }
        
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();
        EmployeeItem selectedEmp = (EmployeeItem) employeeComboBox.getSelectedItem();

        if (editUser != null) {
            editUser.setUsername(username);
            editUser.setPassword(password);
            editUser.setRole(role);
            editUser.setEmployeeId(selectedEmp.id);
            if (userDAO.updateUser(editUser)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            User newUser = new User(0, username, password, role, selectedEmp.id);
            if (userDAO.addUser(newUser)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add user (Username might already exist).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }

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
