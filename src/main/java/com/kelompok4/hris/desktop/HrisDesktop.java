package com.kelompok4.hris.desktop;

import com.formdev.flatlaf.FlatLightLaf;
import com.kelompok4.hris.desktop.ui.LoginForm;
import com.kelompok4.hris.desktop.ui.UIHelper;

import javax.swing.*;
import java.awt.*;

public class HrisDesktop {
    public static void main(String[] args) {
        // Setup modern Look and Feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            // Global UI overrides
            UIManager.put("defaultFont", UIHelper.FONT_BODY);
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("ProgressBar.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 10);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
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
