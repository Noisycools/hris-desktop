package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private User loggedInUser;
    private EmployeeDAO employeeDAO;

    public DashboardPanel(User user) {
        this.loggedInUser = user;
        this.employeeDAO = new EmployeeDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
    }

    private void initComponents() {
        // Title
        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        
        List<Employee> employees = employeeDAO.getAllEmployees();
        
        statsPanel.add(createStatCard("Total Employees", String.valueOf(employees.size())));
        statsPanel.add(createStatCard("Active Departments", String.valueOf(getDepartmentCount(employees))));
        statsPanel.add(createStatCard("Total Salary Expense", "$" + String.format("%.2f", getTotalSalary(employees))));
        
        // Chart Panel
        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        JFreeChart chart = createDepartmentChart(employees);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartContainer.add(chartPanel, BorderLayout.CENTER);

        // Center Area (Stats + Chart)
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(chartContainer, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));

        card.add(titleLabel);
        card.add(valueLabel);
        return card;
    }

    private int getDepartmentCount(List<Employee> employees) {
        return (int) employees.stream()
                .map(Employee::getDepartment)
                .filter(dept -> dept != null && !dept.isEmpty())
                .distinct()
                .count();
    }

    private double getTotalSalary(List<Employee> employees) {
        return employees.stream()
                .mapToDouble(Employee::getSalary)
                .sum();
    }

    private JFreeChart createDepartmentChart(List<Employee> employees) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        Map<String, Integer> deptCounts = new HashMap<>();
        for (Employee emp : employees) {
            String dept = emp.getDepartment();
            if (dept == null || dept.isEmpty()) dept = "Unassigned";
            deptCounts.put(dept, deptCounts.getOrDefault(dept, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : deptCounts.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        return ChartFactory.createPieChart(
                "Employees by Department",
                dataset,
                true, // legend
                true, // tooltips
                false // urls
        );
    }
}
