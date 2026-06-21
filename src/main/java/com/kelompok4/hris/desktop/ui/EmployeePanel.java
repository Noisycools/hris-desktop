package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmployeePanel extends JPanel {

    private User loggedInUser;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private EmployeeDAO employeeDAO;

    public EmployeePanel(User user) {
        this.loggedInUser = user;
        this.employeeDAO = new EmployeeDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadEmployeeData();
    }

    private void initComponents() {
        // Top section
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Employee Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "First Name", "Last Name", "Email", "Department", "Position", "Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel for buttons (Only for admins)
        if ("admin".equalsIgnoreCase(loggedInUser.getRole())) {
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            
            JButton addButton = new JButton("Add Employee");
            addButton.addActionListener(e -> showEmployeeDialog(null));
            bottomPanel.add(addButton);

            JButton editButton = new JButton("Edit Employee");
            editButton.addActionListener(e -> {
                int selectedRow = employeeTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    Employee emp = employeeDAO.getEmployeeById(id);
                    showEmployeeDialog(emp);
                } else {
                    JOptionPane.showMessageDialog(this, "Please select an employee to edit.");
                }
            });
            bottomPanel.add(editButton);

            JButton deleteButton = new JButton("Delete Employee");
            deleteButton.addActionListener(e -> {
                int selectedRow = employeeTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this employee?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (employeeDAO.deleteEmployee(id)) {
                            loadEmployeeData();
                        } else {
                            JOptionPane.showMessageDialog(this, "Error deleting employee.");
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select an employee to delete.");
                }
            });
            bottomPanel.add(deleteButton);
            
            add(bottomPanel, BorderLayout.SOUTH);
        }
    }

    private void loadEmployeeData() {
        tableModel.setRowCount(0);
        
        List<Employee> employees;
        if ("admin".equalsIgnoreCase(loggedInUser.getRole())) {
            employees = employeeDAO.getAllEmployees();
        } else {
            // Regular users only see their own record in the table or all records depending on policy
            // For simplicity, let's show all employees but they can't edit
            employees = employeeDAO.getAllEmployees(); 
        }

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
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        EmployeeDialog dialog = new EmployeeDialog((JFrame) parentWindow, employee, employeeDAO);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadEmployeeData();
        }
    }
}
