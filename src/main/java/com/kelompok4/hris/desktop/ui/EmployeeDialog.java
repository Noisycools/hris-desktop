package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;

import javax.swing.*;
import java.awt.*;

public class EmployeeDialog extends JDialog {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField departmentField;
    private JTextField positionField;
    private JTextField salaryField;

    private Employee employee;
    private EmployeeDAO employeeDAO;
    private boolean saved = false;

    public EmployeeDialog(JFrame parent, Employee employee, EmployeeDAO employeeDAO) {
        super(parent, employee == null ? "Add Employee" : "Edit Employee", true);
        this.employee = employee;
        this.employeeDAO = employeeDAO;

        setSize(400, 350);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents();
        if (employee != null) {
            populateFields();
        }
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("First Name:"), gbc);
        firstNameField = new JTextField(20); gbc.gridx = 1; panel.add(firstNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Last Name:"), gbc);
        lastNameField = new JTextField(20); gbc.gridx = 1; panel.add(lastNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(20); gbc.gridx = 1; panel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Department:"), gbc);
        departmentField = new JTextField(20); gbc.gridx = 1; panel.add(departmentField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Position:"), gbc);
        positionField = new JTextField(20); gbc.gridx = 1; panel.add(positionField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; panel.add(new JLabel("Salary:"), gbc);
        salaryField = new JTextField(20); gbc.gridx = 1; panel.add(salaryField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveEmployee());
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.EAST;
        panel.add(buttonPanel, gbc);

        add(panel);
    }

    private void populateFields() {
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        emailField.setText(employee.getEmail());
        departmentField.setText(employee.getDepartment());
        positionField.setText(employee.getPosition());
        salaryField.setText(String.valueOf(employee.getSalary()));
    }

    private void saveEmployee() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String position = positionField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "First Name, Last Name, and Email are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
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
            JOptionPane.showMessageDialog(this, "Invalid salary format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
