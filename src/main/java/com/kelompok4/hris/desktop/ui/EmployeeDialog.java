package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.DepartmentDAO;
import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.dao.PositionDAO;
import com.kelompok4.hris.desktop.models.Department;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.Position;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

public class EmployeeDialog extends JDialog {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JComboBox<Department> departmentCombo;
    private JComboBox<Position> positionCombo;
    private JTextField salaryField;
    
    private JLabel firstNameError;
    private JLabel lastNameError;
    private JLabel emailError;
    private JLabel salaryError;

    private Employee employee;
    private EmployeeDAO employeeDAO;
    private DepartmentDAO departmentDAO;
    private PositionDAO positionDAO;
    private boolean saved = false;

    public EmployeeDialog(JFrame parent, Employee employee, EmployeeDAO employeeDAO) {
        super(parent, employee == null ? "Add Employee" : "Edit Employee", true);
        this.employee = employee;
        this.employeeDAO = employeeDAO;
        this.departmentDAO = new DepartmentDAO();
        this.positionDAO = new PositionDAO();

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
        
        // Department Combo
        gbc.gridx = 0; gbc.gridy = row * 2; gbc.gridwidth = 1; gbc.weightx = 0.3;
        JLabel deptLabel = new JLabel("Department *");
        deptLabel.setFont(UIHelper.FONT_BODY);
        deptLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        formPanel.add(deptLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        departmentCombo = new JComboBox<>();
        departmentCombo.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        formPanel.add(departmentCombo, gbc);
        row++;

        // Position Combo
        gbc.gridx = 0; gbc.gridy = row * 2; gbc.weightx = 0.3;
        JLabel posLabel = new JLabel("Position *");
        posLabel.setFont(UIHelper.FONT_BODY);
        posLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        formPanel.add(posLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        positionCombo = new JComboBox<>();
        positionCombo.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        formPanel.add(positionCombo, gbc);
        row++;
        
        salaryField = new JTextField(20);
        UIHelper.makeNumericOnly(salaryField);
        salaryError = createErrorLabel();
        addFormField(formPanel, gbc, row++, "Salary ($)", "e.g., 5000", salaryField, salaryError);

        loadDepartments();
        
        departmentCombo.addActionListener(e -> {
            Department selectedDept = (Department) departmentCombo.getSelectedItem();
            loadPositions(selectedDept != null ? selectedDept.getId() : -1);
        });

        // For new employee, do not select automatically
        if (employee == null) {
            departmentCombo.setSelectedIndex(-1);
            positionCombo.removeAllItems();
        }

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
    
    private void loadDepartments() {
        List<Department> depts = departmentDAO.getAllDepartments();
        for (Department d : depts) {
            if ("Active".equalsIgnoreCase(d.getStatus())) {
                departmentCombo.addItem(d);
            }
        }
    }
    
    private void loadPositions(int departmentId) {
        positionCombo.removeAllItems();
        if (departmentId != -1) {
            List<Position> posList = positionDAO.getPositionsByDepartmentId(departmentId);
            for (Position p : posList) {
                if ("Active".equalsIgnoreCase(p.getStatus())) {
                    positionCombo.addItem(p);
                }
            }
        }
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
        
        // Select Department
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            if (departmentCombo.getItemAt(i).getId() == employee.getDepartmentId()) {
                departmentCombo.setSelectedIndex(i);
                break;
            }
        }
        
        // Select Position
        for (int i = 0; i < positionCombo.getItemCount(); i++) {
            if (positionCombo.getItemAt(i).getId() == employee.getPositionId()) {
                positionCombo.setSelectedIndex(i);
                break;
            }
        }
        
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
        
        Position selectedPosition = (Position) positionCombo.getSelectedItem();
        if (selectedPosition == null) {
            JOptionPane.showMessageDialog(this, "Please select a valid Position.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();

            double salary = 0;
            if (!salaryField.getText().trim().isEmpty()) {
                salary = Double.parseDouble(salaryField.getText().trim());
            }

            if (employee == null) {
                // For new employee, ID is 0. Using positionId
                employee = new Employee(0, firstName, lastName, email, selectedPosition.getId(), selectedPosition.getDepartmentId(), selectedPosition.getDepartmentName(), selectedPosition.getName(), salary);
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
                employee.setPositionId(selectedPosition.getId());
                employee.setDepartmentId(selectedPosition.getDepartmentId());
                employee.setDepartment(selectedPosition.getDepartmentName());
                employee.setPosition(selectedPosition.getName());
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
