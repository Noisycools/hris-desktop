package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SidebarPanel extends JPanel {

    private MainFrame mainFrame;
    private User loggedInUser;
    
    private boolean isCollapsed = false;
    private final int expandedWidth = 250;
    private final int collapsedWidth = 70;
    
    private JLabel titleLabel;
    private JLabel userLabel;
    private JButton toggleBtn;
    private JButton refreshButton;
    private JButton logoutButton;
    
    private List<NavButton> navButtons = new ArrayList<>();

    public SidebarPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.loggedInUser = user;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UIHelper.COLOR_SIDEBAR_BG);
        setPreferredSize(new Dimension(expandedWidth, 0)); 
        
        initComponents();
    }

    private void initComponents() {
        // Toggle Button Area
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setMaximumSize(new Dimension(expandedWidth, 50));
        
        toggleBtn = new JButton();
        toggleBtn.setFocusPainted(false);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setContentAreaFilled(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        FlatSVGIcon menuIcon = UIHelper.getIcon("actions/menu.svg", 24);
        if (menuIcon != null) {
            toggleBtn.setIcon(menuIcon);
        } else {
            toggleBtn.setText("☰");
            toggleBtn.setFont(new Font("SansSerif", Font.BOLD, 20));
            toggleBtn.setForeground(UIHelper.COLOR_SIDEBAR_TEXT);
        }
        toggleBtn.addActionListener(e -> toggleSidebar());
        
        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        togglePanel.setOpaque(false);
        togglePanel.add(toggleBtn);
        topPanel.add(togglePanel, BorderLayout.WEST);
        
        add(topPanel);

        // App Title or Logo Area
        titleLabel = new JLabel("HRIS System");
        titleLabel.setFont(UIHelper.FONT_H2);
        titleLabel.setForeground(UIHelper.COLOR_SIDEBAR_TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(titleLabel);

        // User Info
        userLabel = new JLabel(loggedInUser.getUsername());
        userLabel.setFont(UIHelper.FONT_BODY);
        userLabel.setForeground(Color.LIGHT_GRAY);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 20, 10));
        add(userLabel);

        // Navigation Buttons (RBAC-aware)
        RBACManager rbac = RBACManager.getInstance();
        if (rbac.hasPermission(loggedInUser, "dashboard.view")) {
            addNavButton("Dashboard", "Dashboard", "actions/home.svg");
        }
        if (rbac.hasAnyPermission(loggedInUser, "employee.view", "attendance.view", "payroll.view")) {
            addNavButton("Self Service", "ESS", "actions/user.svg");
        }
        if (rbac.hasPermission(loggedInUser, "employee.view")) {
            addNavButton("Employees", "Employees", "actions/users.svg");
        }
        if (rbac.hasPermission(loggedInUser, "department.view")) {
            addNavButton("Departments", "Departments", "actions/bank.svg");
        }
        if (rbac.hasPermission(loggedInUser, "position.view")) {
            addNavButton("Positions", "Positions", "actions/calendar.svg");
        }
        if (rbac.hasPermission(loggedInUser, "user.view")) {
            addNavButton("Users", "Users", "actions/settings.svg");
        }
        if (rbac.hasPermission(loggedInUser, "payroll.view")) {
            addNavButton("Payroll", "Payroll", "actions/bank.svg");
        }
        if (rbac.hasPermission(loggedInUser, "attendance.view")) {
            addNavButton("Attendance", "Attendance", "actions/calendar.svg");
        }
        if (rbac.hasPermission(loggedInUser, "rbac.manage")) {
            addNavButton("RBAC", "RBAC", "actions/lock.svg");
        }

        add(Box.createVerticalGlue()); // Push logout and refresh to the bottom

        // Refresh Button
        refreshButton = new JButton("Refresh");
        refreshButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        refreshButton.setMaximumSize(new Dimension(210, 45));
        refreshButton.setBackground(UIHelper.COLOR_SIDEBAR_BG);
        refreshButton.setForeground(UIHelper.COLOR_SIDEBAR_TEXT);
        refreshButton.setFont(UIHelper.FONT_SUBTITLE);
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.putClientProperty("FlatLaf.style", "arc: 8; borderColor: #3B82F6; borderWidth: 1;");
        
        FlatSVGIcon refreshIcon = UIHelper.getIcon("actions/refresh.svg", 20); // Make sure the path or icon exists, or fallback text icon
        if (refreshIcon != null) {
            refreshButton.setIcon(refreshIcon);
            refreshButton.setIconTextGap(15);
        } else {
            refreshButton.setText("Refresh");
        }
        
        refreshButton.addActionListener(e -> {
            mainFrame.refreshData();
            JOptionPane.showMessageDialog(mainFrame, "Data has been refreshed successfully.", "Refresh Success", JOptionPane.INFORMATION_MESSAGE);
        });
        
        add(refreshButton);
        add(Box.createVerticalStrut(10));

        // Logout Button
        logoutButton = new JButton("Logout");
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(210, 45));
        logoutButton.setBackground(UIHelper.COLOR_DANGER);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(UIHelper.FONT_SUBTITLE);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.putClientProperty("FlatLaf.style", "arc: 8; borderWidth: 0;");
        
        FlatSVGIcon logoutIcon = UIHelper.getIcon("actions/exit.svg", 20);
        if (logoutIcon != null) logoutButton.setIcon(logoutIcon);
        
        logoutButton.addActionListener(e -> mainFrame.logout());
        
        add(logoutButton);
        add(Box.createVerticalStrut(30)); // Bottom padding
    }
    
    private void addNavButton(String text, String targetView, String iconPath) {
        NavButton btn = new NavButton(text, targetView, iconPath);
        navButtons.add(btn);
        add(btn);
        add(Box.createVerticalStrut(5));
    }
    
    private void toggleSidebar() {
        isCollapsed = !isCollapsed;
        int newWidth = isCollapsed ? collapsedWidth : expandedWidth;
        setPreferredSize(new Dimension(newWidth, 0));
        
        titleLabel.setVisible(!isCollapsed);
        userLabel.setVisible(!isCollapsed);
        
        for (NavButton btn : navButtons) {
            btn.setCollapsed(isCollapsed);
        }
        
        if (isCollapsed) {
            refreshButton.setText("");
            refreshButton.setToolTipText("Refresh");
            refreshButton.setMaximumSize(new Dimension(50, 45));

            logoutButton.setText("");
            logoutButton.setToolTipText("Logout");
            logoutButton.setMaximumSize(new Dimension(50, 45));
        } else {
            refreshButton.setText("Refresh");
            refreshButton.setToolTipText(null);
            refreshButton.setMaximumSize(new Dimension(210, 45));

            logoutButton.setText("Logout");
            logoutButton.setToolTipText(null);
            logoutButton.setMaximumSize(new Dimension(210, 45));
        }
        
        revalidate();
        repaint();
        if (mainFrame != null) {
            mainFrame.revalidate();
            mainFrame.repaint();
        }
    }

    public void setActiveView(String viewName) {
        for (NavButton btn : navButtons) {
            btn.setActive(btn.targetView.equals(viewName));
        }
    }

    private class NavButton extends JButton {
        private String textLabel;
        private String targetView;
        private boolean active;
        
        public NavButton(String text, String targetView, String iconPath) {
            super(text);
            this.textLabel = text;
            this.targetView = targetView;
            
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setMaximumSize(new Dimension(210, 45));
            setBackground(UIHelper.COLOR_SIDEBAR_BG);
            setForeground(UIHelper.COLOR_SIDEBAR_TEXT);
            setFont(UIHelper.FONT_SUBTITLE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            putClientProperty("FlatLaf.style", "arc: 8; borderWidth: 0;");
            
            FlatSVGIcon icon = UIHelper.getIcon(iconPath, 20);
            if (icon != null) {
                setIcon(icon);
                setIconTextGap(15);
            } else {
                setText("• " + text);
            }
            
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (!active) setBackground(UIHelper.COLOR_SIDEBAR_HOVER);
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (!active) setBackground(UIHelper.COLOR_SIDEBAR_BG);
                }
            });

            addActionListener(e -> mainFrame.switchView(targetView));
        }

        public void setActive(boolean active) {
            this.active = active;
            setBackground(active ? UIHelper.COLOR_SIDEBAR_HOVER : UIHelper.COLOR_SIDEBAR_BG);
        }
        
        public void setCollapsed(boolean collapsed) {
            if (collapsed) {
                setText("");
                setToolTipText(textLabel);
                setMaximumSize(new Dimension(50, 45));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            } else {
                setText(getIcon() != null ? textLabel : "• " + textLabel);
                setToolTipText(null);
                setMaximumSize(new Dimension(210, 45));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            }
        }
    }
}
