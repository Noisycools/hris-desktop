package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.EmployeeDAO;
import com.kelompok4.hris.desktop.models.Employee;
import com.kelompok4.hris.desktop.models.User;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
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

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
    }

    private void initComponents() {
        // Title
        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        add(titleLabel, BorderLayout.NORTH);

        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        
        List<Employee> employees = employeeDAO.getAllEmployees();
        
        statsPanel.add(createStatCard("Total Employees", String.valueOf(employees.size())));
        statsPanel.add(createStatCard("Active Departments", String.valueOf(getDepartmentCount(employees))));
        statsPanel.add(createStatCard("Total Salary Expense", "$" + String.format("%.2f", getTotalSalary(employees))));
        
        // Chart Panel
        JPanel chartContainer = UIHelper.createCardPanel();
        chartContainer.setLayout(new BorderLayout());
        chartContainer.setBorder(BorderFactory.createCompoundBorder(
            chartContainer.getBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JFreeChart chart = createDepartmentChart(employees);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(UIHelper.COLOR_CARD);
        chartPanel.setOpaque(false);
        chartContainer.add(chartPanel, BorderLayout.CENTER);

        // Center Area (Stats + Chart)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(chartContainer, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = UIHelper.createCardPanel();
        card.setLayout(new GridLayout(2, 1, 0, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                card.getBorder(),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_SECONDARY);
        titleLabel.setFont(UIHelper.FONT_SUBTITLE);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        valueLabel.setFont(new Font(UIHelper.FONT_FAMILY, Font.BOLD, 32));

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

        JFreeChart chart = ChartFactory.createPieChart(
                "Employees by Department",
                dataset,
                true, // legend
                true, // tooltips
                false // urls
        );

        chart.setBackgroundPaint(UIHelper.COLOR_CARD);
        chart.getTitle().setFont(UIHelper.FONT_H2);
        chart.getTitle().setPaint(UIHelper.COLOR_TEXT_MAIN);
        chart.getLegend().setBackgroundPaint(UIHelper.COLOR_CARD);
        chart.getLegend().setItemFont(UIHelper.FONT_BODY);
        
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(UIHelper.COLOR_CARD);
        plot.setOutlineVisible(false);
        plot.setLabelFont(UIHelper.FONT_SMALL);
        plot.setLabelBackgroundPaint(UIHelper.COLOR_CARD);
        plot.setLabelShadowPaint(null);
        plot.setLabelOutlinePaint(UIHelper.COLOR_BORDER);
        plot.setShadowPaint(null);

        return chart;
    }
}
