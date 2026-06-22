package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.models.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private User loggedInUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public MainFrame(User user) {
        this.loggedInUser = user;

        setTitle("HRIS - Main Application");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Initialize CardLayout and Content Panel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Add modules to Content Panel
        contentPanel.add(new DashboardPanel(loggedInUser), "Dashboard");
        contentPanel.add(new EmployeeSelfServicePanel(loggedInUser), "ESS");
        contentPanel.add(new EmployeePanel(loggedInUser), "Employees");
        contentPanel.add(new UserManagementPanel(loggedInUser), "Users");
        contentPanel.add(new AttendancePanel(loggedInUser), "Attendance");
        contentPanel.add(new PayrollPanel(loggedInUser), "Payroll");
        contentPanel.add(new RBACPanel(loggedInUser), "RBAC");

        // Initialize Sidebar
        SidebarPanel sidebar = new SidebarPanel(this, loggedInUser);

        // Add to MainFrame
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Show default view
        com.kelompok4.hris.desktop.service.RBACManager rbac = com.kelompok4.hris.desktop.service.RBACManager.getInstance();
        if (rbac.hasPermission(loggedInUser, "dashboard.view")) {
            cardLayout.show(contentPanel, "Dashboard");
        } else {
            cardLayout.show(contentPanel, "ESS");
        }
    }

    public void switchView(String viewName) {
        cardLayout.show(contentPanel, viewName);
    }

    public void logout() {
        this.dispose();
        new LoginForm().setVisible(true);
    }
}
