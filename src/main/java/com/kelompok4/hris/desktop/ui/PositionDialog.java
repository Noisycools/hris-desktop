package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.DepartmentDAO;
import com.kelompok4.hris.desktop.dao.PositionDAO;
import com.kelompok4.hris.desktop.models.Department;
import com.kelompok4.hris.desktop.models.Position;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PositionDialog extends JDialog {

    private JComboBox<Department> deptCombo;
    private JTextField nameField;
    private JTextArea descArea;
    private JComboBox<String> statusCombo;

    private Position position;
    private PositionDAO positionDAO;
    private DepartmentDAO departmentDAO;
    private boolean saved = false;

    public PositionDialog(JFrame parent, Position position, PositionDAO positionDAO) {
        super(parent, position == null ? "Add Position" : "Edit Position", true);
        this.position = position;
        this.positionDAO = positionDAO;
        this.departmentDAO = new DepartmentDAO();

        setSize(400, 500);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(UIHelper.COLOR_BACKGROUND);

        initComponents();
        if (position != null) {
            populateFields();
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIHelper.COLOR_BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(position == null ? "New Position" : "Edit Position");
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
        JLabel deptLabel = new JLabel("Department *");
        deptLabel.setFont(UIHelper.FONT_BODY);
        formPanel.add(deptLabel, gbc);

        gbc.gridy = row++;
        deptCombo = new JComboBox<>();
        loadDepartments();
        deptCombo.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        formPanel.add(deptCombo, gbc);

        gbc.gridy = row++;
        JLabel nameLabel = new JLabel("Position Name *");
        nameLabel.setFont(UIHelper.FONT_BODY);
        formPanel.add(nameLabel, gbc);

        gbc.gridy = row++;
        nameField = new JTextField(20);
        nameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g., Software Engineer");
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
    
    private void loadDepartments() {
        List<Department> depts = departmentDAO.getAllDepartments();
        for (Department d : depts) {
            if ("Active".equalsIgnoreCase(d.getStatus())) {
                deptCombo.addItem(d);
            }
        }
    }

    private void populateFields() {
        // Select the correct department in combobox
        for (int i = 0; i < deptCombo.getItemCount(); i++) {
            if (deptCombo.getItemAt(i).getId() == position.getDepartmentId()) {
                deptCombo.setSelectedIndex(i);
                break;
            }
        }
        nameField.setText(position.getName());
        descArea.setText(position.getDescription());
        statusCombo.setSelectedItem(position.getStatus());
    }

    private void save() {
        Department selectedDept = (Department) deptCombo.getSelectedItem();
        if (selectedDept == null) {
            JOptionPane.showMessageDialog(this, "Department is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Position Name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String desc = descArea.getText().trim();
        String status = (String) statusCombo.getSelectedItem();

        if (position == null) {
            position = new Position(0, selectedDept.getId(), name, desc, status, selectedDept.getName());
            if (positionDAO.addPosition(position)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add position. Name might already exist in this department.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            position.setDepartmentId(selectedDept.getId());
            position.setName(name);
            position.setDescription(desc);
            position.setStatus(status);
            if (positionDAO.updatePosition(position)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update position.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
