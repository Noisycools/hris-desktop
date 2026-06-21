package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.models.Employee;

import javax.swing.*;
import java.awt.*;

public class UserDashboard extends JFrame {

    private User loggedInUser;

    public UserDashboard(User user) {
        this.loggedInUser = user;

        setTitle("Employee Dashboard - HRIS");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome: " + loggedInUser.getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });
        topPanel.add(logoutButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        Employee emp = loggedInUser.getEmployee();

        if (emp != null) {
            centerPanel.add(new JLabel("First Name:"));
            centerPanel.add(new JLabel(emp.getFirstName()));

            centerPanel.add(new JLabel("Last Name:"));
            centerPanel.add(new JLabel(emp.getLastName()));

            centerPanel.add(new JLabel("Email:"));
            centerPanel.add(new JLabel(emp.getEmail()));

            centerPanel.add(new JLabel("Department:"));
            centerPanel.add(new JLabel(emp.getDepartment()));

            centerPanel.add(new JLabel("Position:"));
            centerPanel.add(new JLabel(emp.getPosition()));

            centerPanel.add(new JLabel("Salary:"));
            centerPanel.add(new JLabel(String.valueOf(emp.getSalary())));
        } else {
            JLabel noInfoLabel = new JLabel("No employee information linked to this account.");
            noInfoLabel.setForeground(Color.RED);
            centerPanel.add(noInfoLabel);
        }

        add(centerPanel, BorderLayout.CENTER);
    }
}
