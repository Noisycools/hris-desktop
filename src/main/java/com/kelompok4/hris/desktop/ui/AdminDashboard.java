package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {

    private User loggedInUser;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private EmployeeDAO employeeDAO;

    public AdminDashboard(User user) {
        this.loggedInUser = user;
        this.employeeDAO = new EmployeeDAO();

        setTitle("Admin Dashboard - HRIS");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIHelper.COLOR_BACKGROUND);

        initComponents();
        loadEmployeeData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UIHelper.COLOR_CARD);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIHelper.COLOR_BORDER));
        
        JLabel welcomeLabel = new JLabel("Welcome Admin: " + loggedInUser.getUsername());
        welcomeLabel.setFont(UIHelper.FONT_H2);
        welcomeLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        
        JButton logoutButton = new JButton("Logout");
        UIHelper.styleSecondaryButton(logoutButton);
        logoutButton.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        buttonPanel.setOpaque(false);
        buttonPanel.add(logoutButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);

        // Content Area wrapper
        JPanel contentArea = new JPanel(new BorderLayout(0, 20));
        contentArea.setBackground(UIHelper.COLOR_BACKGROUND);
        contentArea.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // Table Card
        JPanel cardPanel = UIHelper.createCardPanel();
        cardPanel.setLayout(new BorderLayout());
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            cardPanel.getBorder(),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"ID", "First Name", "Last Name", "Email", "Department", "Position", "Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        UIHelper.styleTable(employeeTable);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        cardPanel.add(scrollPane, BorderLayout.CENTER);
        contentArea.add(cardPanel, BorderLayout.CENTER);

        // Bottom panel for buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomPanel.setOpaque(false);
        
        JButton addButton = new JButton("Add Employee");
        UIHelper.stylePrimaryButton(addButton);
        addButton.addActionListener(e -> showEmployeeDialog(null));
        bottomPanel.add(addButton);

        JButton editButton = new JButton("Edit Employee");
        UIHelper.styleSecondaryButton(editButton);
        editButton.addActionListener(e -> {
            int selectedRow = employeeTable.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                Employee emp = employeeDAO.getEmployeeById(id);
                showEmployeeDialog(emp);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        bottomPanel.add(editButton);

        JButton deleteButton = new JButton("Delete Employee");
        UIHelper.styleDangerButton(deleteButton);
        deleteButton.addActionListener(e -> {
            int selectedRow = employeeTable.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this employee?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (employeeDAO.deleteEmployee(id)) {
                        loadEmployeeData();
                    } else {
                        JOptionPane.showMessageDialog(this, "Error deleting employee.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        bottomPanel.add(deleteButton);
        
        contentArea.add(bottomPanel, BorderLayout.SOUTH);
        
        add(contentArea, BorderLayout.CENTER);
    }

    private void loadEmployeeData() {
        tableModel.setRowCount(0);
        List<Employee> employees = employeeDAO.getAllEmployees();
        for (Employee emp : employees) {
            tableModel.addRow(new Object[]{
                    emp.getId(),
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getEmail(),
                    emp.getDepartment(),
                    emp.getPosition(),
                    emp.getSalary()
            });
        }
    }

    private void showEmployeeDialog(Employee employee) {
        EmployeeDialog dialog = new EmployeeDialog(this, employee, employeeDAO);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadEmployeeData();
        }
    }
}
