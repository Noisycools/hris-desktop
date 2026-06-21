package com.kelompok4.hris.desktop;

import com.formdev.flatlaf.FlatLightLaf;
import com.kelompok4.hris.desktop.ui.LoginForm;

import javax.swing.*;

public class HrisDesktop {
    public static void main(String[] args) {
        // Setup modern Look and Feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // Launch Application
        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}
