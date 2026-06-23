package com.kelompok4.hris.desktop.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

public class UIHelper {

    // Modern SaaS Colors
    public static final Color COLOR_BACKGROUND = new Color(245, 247, 250); // #F5F7FA
    public static final Color COLOR_CARD = new Color(255, 255, 255);       // #FFFFFF
    public static final Color COLOR_PRIMARY = new Color(37, 99, 235);      // #2563EB
    public static final Color COLOR_PRIMARY_HOVER = new Color(29, 78, 216);// #1D4ED8
    public static final Color COLOR_TEXT_MAIN = new Color(31, 41, 55);     // #1F2937
    public static final Color COLOR_TEXT_SECONDARY = new Color(107, 114, 128); // #6B7280
    public static final Color COLOR_BORDER = new Color(229, 231, 235);     // #E5E7EB
    
    // Sidebar Colors
    public static final Color COLOR_SIDEBAR_BG = new Color(37, 99, 235);    // #2563EB
    public static final Color COLOR_SIDEBAR_TEXT = new Color(255, 255, 255); // #FFFFFF
    public static final Color COLOR_SIDEBAR_HOVER = new Color(29, 78, 216); // #1D4ED8
    public static final Color COLOR_SIDEBAR_ACTIVE = new Color(30, 64, 175);// #1E40AF

    // State Colors
    public static final Color COLOR_SUCCESS = new Color(16, 185, 129);     // #10B981
    public static final Color COLOR_WARNING = new Color(245, 158, 11);     // #F59E0B
    public static final Color COLOR_DANGER = new Color(239, 68, 68);       // #EF4444

    // Font Configuration
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_H1 = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_H2 = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);

    // Validation Regex
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z\\s'-]+$");

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name).matches() && !name.trim().isEmpty();
    }

    public static String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("en", "US"));
        return format.format(amount);
    }

    public static void makeNumericOnly(JTextField textField) {
        ((AbstractDocument) textField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                if (string.matches("\\d+")) {
                    super.insertString(fb, offset, string, attr);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return;
                if (text.matches("\\d+")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    public static FlatSVGIcon getIcon(String name, int size) {
        try {
            FlatSVGIcon icon = new FlatSVGIcon("icons/" + name, size, size, UIHelper.class.getClassLoader());
            if (icon.hasFound()) {
                // Ensure icon color adapts to sidebar text color (white)
                FlatSVGIcon.ColorFilter filter = new FlatSVGIcon.ColorFilter(color -> COLOR_SIDEBAR_TEXT);
                icon.setColorFilter(filter);
                return icon;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public static void stylePrimaryButton(JButton button) {
        button.setBackground(COLOR_PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BODY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 2; innerFocusWidth: 0;");
    }

    public static void styleDangerButton(JButton button) {
        button.setBackground(COLOR_DANGER);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BODY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; focusWidth: 2; innerFocusWidth: 0;");
    }

    public static void styleSecondaryButton(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(COLOR_TEXT_MAIN);
        button.setFont(FONT_BODY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #E5E7EB; borderWidth: 1; focusWidth: 2; innerFocusWidth: 0;");
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(COLOR_CARD);
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #E5E7EB; borderWidth: 1;");
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(50); // Taller rows for modern look
        table.setFont(FONT_BODY);
        table.setForeground(COLOR_TEXT_MAIN);
        table.setSelectionBackground(new Color(243, 244, 246)); // #F3F4F6 (Tailwind gray-100)
        table.setSelectionForeground(COLOR_TEXT_MAIN);
        table.setGridColor(COLOR_BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.putClientProperty(FlatClientProperties.STYLE, "rowHighlightBackground: #F9FAFB; selectionBackground: #F3F4F6; selectionInactiveBackground: #F3F4F6; selectionForeground: #1F2937; selectionInactiveForeground: #1F2937;"); 

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(FONT_FAMILY, Font.BOLD, 12)); // Smaller bold headers
        header.setBackground(new Color(249, 250, 251)); // #F9FAFB (Tailwind gray-50)
        header.setForeground(COLOR_TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 45));
        
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    setText(value.toString().toUpperCase()); // Uppercase header text
                }
                setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16)); // Header padding
                return c;
            }
        };
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        header.setDefaultRenderer(headerRenderer);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        
        // Add padding to standard cells
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16)); // Cell padding
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(String.class, cellRenderer);
        table.setDefaultRenderer(Number.class, cellRenderer);
        table.setDefaultRenderer(Boolean.class, cellRenderer);
    }

    // Custom Renderers
    public static class CurrencyRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof Number) {
                value = formatCurrency(((Number) value).doubleValue());
            }
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            return c;
        }
    }

    public static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12)); // Center vertically, adjusted for height 50
            panel.setOpaque(true);
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            panel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16)); // Added horizontal padding

            if (value != null) {
                String status = value.toString();
                JLabel badge = new JLabel(status);
                badge.setFont(new Font(FONT_FAMILY, Font.BOLD, 11)); // Tailwind style small bold badge
                badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
                badge.setOpaque(false); // We draw the rounded rect manually

                Color bg, fg;
                switch (status.toLowerCase()) {
                    case "present":
                    case "active":
                    case "approved":
                        bg = new Color(209, 250, 229); // Light Green
                        fg = new Color(6, 95, 70); // Dark Green
                        break;
                    case "absent":
                    case "rejected":
                    case "inactive":
                        bg = new Color(254, 226, 226); // Light Red
                        fg = new Color(153, 27, 27); // Dark Red
                        break;
                    case "leave":
                    case "pending":
                        bg = new Color(254, 243, 199); // Light Yellow
                        fg = new Color(146, 64, 14); // Dark Yellow
                        break;
                    default:
                        bg = new Color(243, 244, 246); // Light Gray
                        fg = new Color(55, 65, 81); // Dark Gray
                }
                badge.setForeground(fg);
                
                JPanel badgeContainer = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(bg);
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                        g2.dispose();
                    }
                };
                badgeContainer.setOpaque(false);
                badgeContainer.add(badge);
                panel.add(badgeContainer);
            }
            return panel;
        }
    }
}
