package com.kelompok4.hris.desktop.ui;

import com.kelompok4.hris.desktop.dao.PositionDAO;
import com.kelompok4.hris.desktop.models.Position;
import com.kelompok4.hris.desktop.models.User;
import com.kelompok4.hris.desktop.service.RBACManager;
import com.kelompok4.hris.desktop.ui.components.ModernTablePanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PositionPanel extends JPanel {

    private User loggedInUser;
    private PositionDAO positionDAO;
    private ModernTablePanel tablePanel;
    private String[] columns = {"ID", "Department", "Name", "Description", "Status"};

    public PositionPanel(User user) {
        this.loggedInUser = user;
        this.positionDAO = new PositionDAO();

        setLayout(new BorderLayout(20, 20));
        setBackground(UIHelper.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Position Master Data");
        titleLabel.setFont(UIHelper.FONT_H1);
        titleLabel.setForeground(UIHelper.COLOR_TEXT_MAIN);
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        RBACManager rbac = RBACManager.getInstance();
        boolean canEdit = rbac.hasPermission(loggedInUser, "position.edit");
        boolean canDelete = rbac.hasPermission(loggedInUser, "position.delete");
        boolean canCreate = rbac.hasPermission(loggedInUser, "position.create");

        ModernTablePanel.ActionColumnHandler handler = null;
        if (canEdit || canDelete) {
            handler = new ModernTablePanel.ActionColumnHandler() {
                @Override
                public void onEdit(Object[] rowData) {
                    if (!canEdit) {
                        JOptionPane.showMessageDialog(PositionPanel.this, "No permission to edit.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    Position pos = positionDAO.getPositionById(id);
                    showDialog(pos);
                }

                @Override
                public void onDelete(Object[] rowData) {
                    if (!canDelete) {
                        JOptionPane.showMessageDialog(PositionPanel.this, "No permission to delete.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int id = (int) rowData[0];
                    int confirm = JOptionPane.showConfirmDialog(PositionPanel.this, 
                        "Are you sure you want to delete this position?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (positionDAO.deletePosition(id)) {
                            loadData();
                        } else {
                            JOptionPane.showMessageDialog(PositionPanel.this, "Cannot delete position. It may be assigned to an employee.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            };
        }

        tablePanel = new ModernTablePanel(handler);
        
        if (canCreate) {
            tablePanel.setAddAction(e -> showDialog(null));
        } else {
            tablePanel.setAddButtonVisible(false);
        }

        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadData() {
        List<Position> list = positionDAO.getAllPositions();
        List<Object[]> dataList = new ArrayList<>();

        for (Position p : list) {
            dataList.add(new Object[]{
                    p.getId(),
                    p.getDepartmentName(),
                    p.getName(),
                    p.getDescription(),
                    p.getStatus()
            });
        }

        tablePanel.setTableData(columns, dataList);

        SwingUtilities.invokeLater(() -> {
            try {
                // Apply BadgeRenderer to Status column (index 4)
                tablePanel.getTable().getColumnModel().getColumn(4).setCellRenderer(new UIHelper.BadgeRenderer());
            } catch (Exception ex) {
            }
        });
    }

    private void showDialog(Position pos) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        PositionDialog dialog = new PositionDialog((JFrame) parentWindow, pos, positionDAO);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
        }
    }
}
