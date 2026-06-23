package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.regex.Pattern;

public class EmployeeDialog extends JDialog {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField departmentField;
    private JTextField positionField;
    private JTextField salaryField;
    
    private JLabel firstNameError;
    private JLabel lastNameError;
    private JLabel emailError;
    private JLabel salaryError;

    private Employee employee;
    private EmployeeDAO employeeDAO;
    private boolean saved = false;

    public EmployeeDialog(JFrame parent, Employee employee, EmployeeDAO employeeDAO) {
        super(parent, employee == null ? "Add Employee" : "Edit Employee", true);
        this.employee = employee;
        this.employeeDAO = employeeDAO;

        setSize(500, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.COLOR_BACKGROUND);

        initComponents();
        if (employee != null) {
            populateFields();
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.COLOR_BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel titleLabel = new JLabel(employee == null ? "New Employee Details" : "Edit Employee Details");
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
        
        firstNameField = new JTextField(20);
        firstNameError = createErrorLabel();
        addFormField(formPanel, gbc, row++, "First Name *", "e.g., John", firstNameField, firstNameError);
        
        lastNameField = new JTextField(20);
        lastNameError = createErrorLabel();
        addFormField(formPanel, gbc, row++, "Last Name *", "e.g., Doe", lastNameField, lastNameError);
        
        emailField = new JTextField(20);
        emailError = createErrorLabel();
        addFormField(formPanel, gbc, row++, "Email Address *", "john.doe@example.com", emailField, emailError);
        
        departmentField = new JTextField(20);
        addFormField(formPanel, gbc, row++, "Department", "e.g., Engineering", departmentField, null);
        
        positionField = new JTextField(20);
        addFormField(formPanel, gbc, row++, "Position", "e.g., Software Engineer", positionField, null);
        
        salaryField = new JTextField(20);
        UIHelper.makeNumericOnly(salaryField);
        salaryError = createErrorLabel();
        addFormField(formPanel, gbc, row++, "Salary (Rp)", "e.g., 7500000", salaryField, salaryError);

        setupLiveValidation();

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton cancelButton = new JButton("Cancel");
        UIHelper.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        JButton saveButton = new JButton("Save Changes");
        UIHelper.stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> saveEmployee());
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
        
        if (errorLabel != null) {
            gbc.gridx = 1;
            gbc.gridy = row * 2 + 1;
            gbc.insets = new Insets(0, 10, 8, 10);
            panel.add(errorLabel, gbc);
            gbc.insets = new Insets(8, 10, 2, 10); // reset for next row
        }
    }
    
    private void setupLiveValidation() {
        DocumentListener validator = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validateFields(); }
            public void removeUpdate(DocumentEvent e) { validateFields(); }
            public void changedUpdate(DocumentEvent e) { validateFields(); }
        };
        firstNameField.getDocument().addDocumentListener(validator);
        lastNameField.getDocument().addDocumentListener(validator);
        emailField.getDocument().addDocumentListener(validator);
    }
    
    private boolean validateFields() {
        boolean isValid = true;
        
        if (firstNameField.getText().trim().isEmpty()) {
            showError(firstNameField, firstNameError, "First name is required.");
            isValid = false;
        } else if (!Pattern.matches("^[a-zA-Z\\s]+$", firstNameField.getText().trim())) {
            showError(firstNameField, firstNameError, "Name must contain only letters.");
            isValid = false;
        } else {
            clearError(firstNameField, firstNameError);
        }

        if (lastNameField.getText().trim().isEmpty()) {
            showError(lastNameField, lastNameError, "Last name is required.");
            isValid = false;
        } else if (!Pattern.matches("^[a-zA-Z\\s]+$", lastNameField.getText().trim())) {
            showError(lastNameField, lastNameError, "Name must contain only letters.");
            isValid = false;
        } else {
            clearError(lastNameField, lastNameError);
        }

        if (emailField.getText().trim().isEmpty()) {
            showError(emailField, emailError, "Email is required.");
            isValid = false;
        } else if (!UIHelper.isValidEmail(emailField.getText().trim())) {
            showError(emailField, emailError, "Please enter a valid email address.");
            isValid = false;
        } else {
            clearError(emailField, emailError);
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

    private void populateFields() {
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        emailField.setText(employee.getEmail());
        departmentField.setText(employee.getDepartment());
        positionField.setText(employee.getPosition());
        
        // Convert to string without scientific notation
        if (employee.getSalary() == Math.floor(employee.getSalary())) {
            salaryField.setText(String.format("%.0f", employee.getSalary()));
        } else {
            salaryField.setText(String.valueOf(employee.getSalary()));
        }
    }

    private void saveEmployee() {
        if (!validateFields()) {
            return;
        }
        
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String position = positionField.getText().trim();

            double salary = 0;
            if (!salaryField.getText().trim().isEmpty()) {
                salary = Double.parseDouble(salaryField.getText().trim());
            }

            if (employee == null) {
                employee = new Employee(0, firstName, lastName, email, department, position, salary);
                if (employeeDAO.addEmployee(employee)) {
                    saved = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add employee.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                employee.setFirstName(firstName);
                employee.setLastName(lastName);
                employee.setEmail(email);
                employee.setDepartment(department);
                employee.setPosition(position);
                employee.setSalary(salary);
                if (employeeDAO.updateEmployee(employee)) {
                    saved = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update employee.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (NumberFormatException ex) {
            showError(salaryField, salaryError, "Invalid salary format.");
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
