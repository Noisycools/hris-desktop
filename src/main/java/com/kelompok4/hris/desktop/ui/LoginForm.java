package com.kelompok4.hris.desktop.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.kelompok4.hris.desktop.dao.UserDAO;
import com.kelompok4.hris.desktop.models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.prefs.Preferences;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JCheckBox rememberMeCheck;
    private JLabel errorLabel;
    
    private Preferences prefs = Preferences.userNodeForPackage(LoginForm.class);
    private final String PREF_USERNAME = "remembered_username";

    public LoginForm() {
        setTitle("HRIS - Login");
        setSize(450, 500); // taller for branding
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);

        initComponents();
        loadPreferences();
    }

    private void initComponents() {
        setLayout(new GridBagLayout()); 
        
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setLayout(new GridBagLayout());
        cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int row = 0;

        // Branding / Logo Area
        JLabel logoLabel = new JLabel("HRIS", SwingConstants.CENTER);
        logoLabel.setFont(new Font(UIHelper.FONT_FAMILY, Font.BOLD, 36));
        logoLabel.setForeground(UIHelper.COLOR_PRIMARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(logoLabel, gbc);

        JLabel subtitleLabel = new JLabel("Enterprise Resource Management", SwingConstants.CENTER);
        subtitleLabel.setFont(UIHelper.FONT_SMALL);
        subtitleLabel.setForeground(UIHelper.COLOR_TEXT_SECONDARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 20, 0);
        cardPanel.add(subtitleLabel, gbc);

        // Username
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(UIHelper.FONT_SUBTITLE);
        userLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        gbc.gridy = row++;
        cardPanel.add(userLabel, gbc);

        usernameField = new JTextField();
        usernameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username");
        usernameField.setPreferredSize(new Dimension(300, 40));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 15, 0);
        cardPanel.add(usernameField, gbc);

        // Password
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UIHelper.FONT_SUBTITLE);
        passLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        gbc.gridy = row++;
        cardPanel.add(passLabel, gbc);

        passwordField = new JPasswordField();
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(passwordField, gbc);

        // Remember Me
        rememberMeCheck = new JCheckBox("Remember me");
        rememberMeCheck.setFont(UIHelper.FONT_BODY);
        rememberMeCheck.setForeground(UIHelper.COLOR_TEXT_SECONDARY);
        rememberMeCheck.setFocusPainted(false);
        rememberMeCheck.setBackground(UIHelper.COLOR_CARD);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 15, 0);
        cardPanel.add(rememberMeCheck, gbc);

        // Error Label (hidden by default)
        errorLabel = new JLabel("");
        errorLabel.setForeground(UIHelper.COLOR_DANGER);
        errorLabel.setFont(UIHelper.FONT_SMALL);
        errorLabel.setVisible(false);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(errorLabel, gbc);

        // Login Button
        loginButton = new JButton("Sign In");
        UIHelper.stylePrimaryButton(loginButton);
        loginButton.setPreferredSize(new Dimension(300, 45));
        
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 0, 0);
        cardPanel.add(loginButton, gbc);

        add(cardPanel); 
        getRootPane().setDefaultButton(loginButton);
    }

    private void loadPreferences() {
        String savedUser = prefs.get(PREF_USERNAME, "");
        if (!savedUser.isEmpty()) {
            usernameField.setText(savedUser);
            rememberMeCheck.setSelected(true);
            passwordField.requestFocus();
        }
    }

    private void showError(String msg) {
        errorLabel.setText("<html>" + msg + "</html>");
        errorLabel.setVisible(true);
        usernameField.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
        passwordField.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
        pack(); // adjust size if needed
    }

    private void clearError() {
        errorLabel.setVisible(false);
        usernameField.putClientProperty(FlatClientProperties.OUTLINE, null);
        passwordField.putClientProperty(FlatClientProperties.OUTLINE, null);
    }

    private void handleLogin() {
        clearError();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            showError("Username is required");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Password is required");
            passwordField.requestFocus();
            return;
        }

        // Set loading state
        loginButton.setText("Signing in...");
        loginButton.setEnabled(false);
        
        // Execute auth in background thread so UI doesn't freeze
        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                // simulated tiny delay to show loading state
                Thread.sleep(300); 
                UserDAO userDAO = new UserDAO();
                return userDAO.authenticate(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        if (rememberMeCheck.isSelected()) {
                            prefs.put(PREF_USERNAME, username);
                        } else {
                            prefs.remove(PREF_USERNAME);
                        }
                        
                        // Auto clock-in logic for employees
                        if (user.getEmployeeId() != null && !"admin".equalsIgnoreCase(user.getRole())) {
                            com.kelompok4.hris.desktop.dao.AttendanceDAO attDao = new com.kelompok4.hris.desktop.dao.AttendanceDAO();
                            if (!attDao.checkAttendanceExistsForToday(user.getEmployeeId())) {
                                com.kelompok4.hris.desktop.models.Attendance att = new com.kelompok4.hris.desktop.models.Attendance();
                                att.setEmployeeId(user.getEmployeeId());
                                att.setDate(new java.sql.Date(System.currentTimeMillis()));
                                att.setTimeIn(new java.sql.Time(System.currentTimeMillis()));
                                att.setStatus("Present");
                                attDao.addAttendance(att);
                            }
                        }

                        LoginForm.this.dispose(); 
                        new MainFrame(user).setVisible(true);
                    } else {
                        showError("Invalid username or password");
                        loginButton.setText("Sign In");
                        loginButton.setEnabled(true);
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                } catch (Exception ex) {
                    showError("Connection error: " + ex.getMessage());
                    loginButton.setText("Sign In");
                    loginButton.setEnabled(true);
                }
            }
        };
        worker.execute();
    }
}
