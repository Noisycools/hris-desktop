package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SidebarPanel extends JPanel {

    private MainFrame mainFrame;
    private User loggedInUser;

    public SidebarPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.loggedInUser = user;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(45, 52, 54)); // Dark styling for sidebar
        setPreferredSize(new Dimension(200, 0));
        
        initComponents();
    }

    private void initComponents() {
        // App Title or Logo Area
        JLabel titleLabel = new JLabel("HRIS System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(titleLabel);

        // User Info
        JLabel userLabel = new JLabel("Hi, " + loggedInUser.getUsername());
        userLabel.setForeground(Color.LIGHT_GRAY);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 20, 10));
        add(userLabel);

        // Navigation Buttons (RBAC-aware)
        RBACManager rbac = RBACManager.getInstance();
        if (rbac.hasPermission(loggedInUser, "dashboard.view")) {
            add(createNavButton("Dashboard", "Dashboard"));
        }
        if (rbac.hasAnyPermission(loggedInUser, "employee.view", "attendance.view", "payroll.view")) {
            add(createNavButton("ESS", "ESS"));
        }
        if (rbac.hasPermission(loggedInUser, "employee.view")) {
            add(createNavButton("Employees", "Employees"));
        }
        if (rbac.hasPermission(loggedInUser, "user.view")) {
            add(createNavButton("Users", "Users"));
        }
        if (rbac.hasPermission(loggedInUser, "payroll.view")) {
            add(createNavButton("Payroll", "Payroll"));
        }
        if (rbac.hasPermission(loggedInUser, "attendance.view")) {
            add(createNavButton("Attendance", "Attendance"));
        }
        if (rbac.hasPermission(loggedInUser, "rbac.manage")) {
            add(createNavButton("RBAC", "RBAC"));
        }

        add(Box.createVerticalGlue()); // Push logout to the bottom

        // Logout Button
        JButton logoutButton = new JButton("Logout");
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(180, 40));
        logoutButton.setBackground(new Color(214, 48, 49));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> mainFrame.logout());
        
        add(logoutButton);
        add(Box.createVerticalStrut(20)); // Bottom padding
    }

    private JButton createNavButton(String text, String targetView) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.setBackground(new Color(45, 52, 54));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // simple hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(99, 110, 114));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(45, 52, 54));
            }
        });

        button.addActionListener(e -> mainFrame.switchView(targetView));
        
        return button;
    }
}
