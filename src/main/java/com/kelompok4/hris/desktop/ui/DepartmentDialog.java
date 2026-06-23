package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.DepartmentDAO;
import com.kelompok4.hris.desktop.models.Department;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;

public class DepartmentDialog extends JDialog {

    private JTextField nameField;
    private JTextArea descArea;
    private JComboBox<String> statusCombo;

    private Department department;
    private DepartmentDAO departmentDAO;
    private boolean saved = false;

    public DepartmentDialog(JFrame parent, Department department, DepartmentDAO departmentDAO) {
        super(parent, department == null ? "Add Department" : "Edit Department", true);
        this.department = department;
        this.departmentDAO = departmentDAO;

        setSize(400, 450);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.COLOR_BACKGROUND);

        initComponents();
        if (department != null) {
            populateFields();
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.COLOR_BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(department == null ? "New Department" : "Edit Department");
        titleLabel.setFont(UIHelper.FONT_H2);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = UIHelper.createCardPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row++;
        JLabel nameLabel = new JLabel("Department Name *");
        nameLabel.setFont(UIHelper.FONT_BODY);
        formPanel.add(nameLabel, gbc);

        gbc.gridy = row++;
        nameField = new JTextField(20);
        nameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g., Engineering");
        nameField.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 5, 10, 5, 10;");
        formPanel.add(nameField, gbc);

        gbc.gridy = row++;
        JLabel descLabel = new JLabel("Description");
        descLabel.setFont(UIHelper.FONT_BODY);
        formPanel.add(descLabel, gbc);

        gbc.gridy = row++;
        descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 5, 10, 5, 10;");
        formPanel.add(new JScrollPane(descArea), gbc);

        gbc.gridy = row++;
        JLabel statusLabel = new JLabel("Status");
        statusLabel.setFont(UIHelper.FONT_BODY);
        formPanel.add(statusLabel, gbc);

        gbc.gridy = row++;
        statusCombo = new JComboBox<>(new String[]{"Active", "Inactive"});
        statusCombo.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        formPanel.add(statusCombo, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton cancelButton = new JButton("Cancel");
        UIHelper.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        JButton saveButton = new JButton("Save Changes");
        UIHelper.stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> save());
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void populateFields() {
        nameField.setText(department.getName());
        descArea.setText(department.getDescription());
        statusCombo.setSelectedItem(department.getStatus());
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department Name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String desc = descArea.getText().trim();
        String status = (String) statusCombo.getSelectedItem();

        if (department == null) {
            department = new Department(0, name, desc, status);
            if (departmentDAO.addDepartment(department)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add department.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            department.setName(name);
            department.setDescription(desc);
            department.setStatus(status);
            if (departmentDAO.updateDepartment(department)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update department.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
