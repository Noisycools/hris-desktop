package com.kelompok4.hris.desktop.ui.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.kelompok4.hris.desktop.ui.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ModernTablePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<Integer> rowsPerPageCombo;
    private JLabel pageInfoLabel;
    private JButton prevButton, nextButton, addButton;

    private String[] columnNames;
    private List<Object[]> allData = new ArrayList<>();
    private List<Object[]> filteredData = new ArrayList<>();

    private int currentPage = 1;
    private int rowsPerPage = 10;
    
    private ActionColumnHandler actionHandler;
    private int actionColumnIndex = -1;
    private int sortColumn = -1;
    private boolean sortAscending = true;

    public interface ActionColumnHandler {
        void onEdit(Object[] rowData);
        void onDelete(Object[] rowData);
    }

    public ModernTablePanel(ActionColumnHandler actionHandler) {
        this.actionHandler = actionHandler;
        setLayout(new BorderLayout());
        setBackground(UIHelper.COLOR_CARD);
        putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #E5E7EB; borderWidth: 1;");

        initComponents();
    }

    private void initComponents() {
        // --- Top Bar ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIHelper.COLOR_CARD);
        topBar.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        searchField = new JTextField(20);
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search...");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        searchField.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterData(); }
        });

        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftTop.setOpaque(false);
        leftTop.add(searchField);
        topBar.add(leftTop, BorderLayout.WEST);

        addButton = new JButton("Add New");
        UIHelper.stylePrimaryButton(addButton);
        FlatSVGIcon addIcon = UIHelper.getIcon("actions/add.svg", 16);
        if(addIcon != null) addButton.setIcon(addIcon);
        
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightTop.setOpaque(false);
        rightTop.add(addButton);
        topBar.add(rightTop, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // --- Table ---
        table = new JTable();
        UIHelper.styleTable(table);
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                if (col != actionColumnIndex && col >= 0) {
                    if (sortColumn == col) {
                        sortAscending = !sortAscending;
                    } else {
                        sortColumn = col;
                        sortAscending = true;
                    }
                    sortData();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIHelper.COLOR_CARD);
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom Bar ---
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(UIHelper.COLOR_CARD);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel leftBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBottom.setOpaque(false);
        leftBottom.add(new JLabel("Rows per page:"));
        rowsPerPageCombo = new JComboBox<>(new Integer[]{5, 10, 20, 50});
        rowsPerPageCombo.setSelectedItem(10);
        rowsPerPageCombo.addActionListener(e -> {
            rowsPerPage = (Integer) rowsPerPageCombo.getSelectedItem();
            currentPage = 1;
            renderPage();
        });
        leftBottom.add(rowsPerPageCombo);
        bottomBar.add(leftBottom, BorderLayout.WEST);

        JPanel rightBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBottom.setOpaque(false);
        
        pageInfoLabel = new JLabel("Page 1 of 1");
        pageInfoLabel.setFont(UIHelper.FONT_BODY);
        rightBottom.add(pageInfoLabel);

        prevButton = new JButton("Prev");
        UIHelper.styleSecondaryButton(prevButton);
        prevButton.addActionListener(e -> {
            if (currentPage > 1) { currentPage--; renderPage(); }
        });
        rightBottom.add(prevButton);

        nextButton = new JButton("Next");
        UIHelper.styleSecondaryButton(nextButton);
        nextButton.addActionListener(e -> {
            if (currentPage < getTotalPages()) { currentPage++; renderPage(); }
        });
        rightBottom.add(nextButton);

        bottomBar.add(rightBottom, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    public void setAddAction(ActionListener listener) {
        for (ActionListener al : addButton.getActionListeners()) {
            addButton.removeActionListener(al);
        }
        if (listener != null) {
            addButton.addActionListener(listener);
            addButton.setVisible(true);
        } else {
            addButton.setVisible(false);
        }
    }
    
    public void setAddButtonVisible(boolean visible) {
        addButton.setVisible(visible);
    }

    public void setTableData(String[] columns, List<Object[]> data) {
        this.columnNames = columns;
        if (actionHandler != null) {
            String[] colsWithAction = Arrays.copyOf(columns, columns.length + 1);
            colsWithAction[colsWithAction.length - 1] = "Actions";
            this.columnNames = colsWithAction;
            this.actionColumnIndex = colsWithAction.length - 1;
        }

        this.allData = new ArrayList<>();
        for(Object[] row : data) {
            if(actionHandler != null) {
                Object[] padded = Arrays.copyOf(row, columnNames.length);
                padded[columnNames.length - 1] = "ACTIONS"; 
                this.allData.add(padded);
            } else {
                this.allData.add(row);
            }
        }
        
        filterData(); 
    }

    public JTable getTable() {
        return table;
    }

    private void filterData() {
        String query = searchField.getText().toLowerCase().trim();
        filteredData.clear();
        if (query.isEmpty()) {
            filteredData.addAll(allData);
        } else {
            for (Object[] row : allData) {
                boolean match = false;
                for (int i = 0; i < (actionHandler != null ? row.length - 1 : row.length); i++) {
                    if (row[i] != null && row[i].toString().toLowerCase().contains(query)) {
                        match = true;
                        break;
                    }
                }
                if (match) filteredData.add(row);
            }
        }
        currentPage = 1;
        sortData(); 
    }

    private void sortData() {
        if (sortColumn >= 0 && sortColumn < (actionHandler != null ? columnNames.length - 1 : columnNames.length)) {
            filteredData.sort((row1, row2) -> {
                Object v1 = row1[sortColumn];
                Object v2 = row2[sortColumn];
                if (v1 == null && v2 == null) return 0;
                if (v1 == null) return sortAscending ? -1 : 1;
                if (v2 == null) return sortAscending ? 1 : -1;

                int cmp;
                if (v1 instanceof Comparable && v2 instanceof Comparable && v1.getClass() == v2.getClass()) {
                    cmp = ((Comparable) v1).compareTo(v2);
                } else {
                    cmp = v1.toString().compareToIgnoreCase(v2.toString());
                }
                return sortAscending ? cmp : -cmp;
            });
        }
        renderPage();
    }

    private int getTotalPages() {
        return (int) Math.ceil((double) filteredData.size() / rowsPerPage);
    }

    private void renderPage() {
        int totalPages = Math.max(1, getTotalPages());
        if (currentPage > totalPages) currentPage = totalPages;

        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, filteredData.size());

        Object[][] pageData = new Object[end - start][];
        for (int i = start; i < end; i++) {
            pageData[i - start] = filteredData.get(i);
        }

        tableModel = new DefaultTableModel(pageData, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == actionColumnIndex;
            }
        };

        table.setModel(tableModel);

        if (actionHandler != null && actionColumnIndex != -1) {
            table.getColumnModel().getColumn(actionColumnIndex).setCellRenderer(new ActionCellRenderer());
            table.getColumnModel().getColumn(actionColumnIndex).setCellEditor(new ActionCellEditor());
            table.getColumnModel().getColumn(actionColumnIndex).setMaxWidth(220); // Increased width
            table.getColumnModel().getColumn(actionColumnIndex).setMinWidth(180); // Increased width
        }

        // Convert ID to loop number and set standard cell padding
        if (columnNames.length > 0 && (columnNames[0].equalsIgnoreCase("ID") || columnNames[0].equalsIgnoreCase("No."))) {
            table.getColumnModel().getColumn(0).setHeaderValue("No.");
            table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    int loopNum = (currentPage - 1) * rowsPerPage + row + 1;
                    Component c = super.getTableCellRendererComponent(table, loopNum, isSelected, hasFocus, row, column);
                    setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                    return c;
                }
            });
            table.getColumnModel().getColumn(0).setMaxWidth(80);
            table.getColumnModel().getColumn(0).setMinWidth(60);
        }

        autoResizeColumnWidths();

        pageInfoLabel.setText(String.format("Page %d of %d", currentPage, totalPages));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }
    
    private void autoResizeColumnWidths() {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        for (int column = 0; column < table.getColumnCount(); column++) {
            if (actionHandler != null && column == actionColumnIndex) continue;
            if (columnNames[0].equalsIgnoreCase("ID") && column == 0) continue; // Skip No. column

            javax.swing.table.TableColumn tableColumn = table.getColumnModel().getColumn(column);
            int preferredWidth = 100; // minimum reasonable width
            
            // Measure Header
            TableCellRenderer headerRenderer = tableColumn.getHeaderRenderer();
            if (headerRenderer == null) headerRenderer = table.getTableHeader().getDefaultRenderer();
            Component headerComp = headerRenderer.getTableCellRendererComponent(table, tableColumn.getHeaderValue(), false, false, 0, column);
            preferredWidth = Math.max(preferredWidth, headerComp.getPreferredSize().width + 20);

            // Measure Data
            for (int row = 0; row < table.getRowCount(); row++) {
                TableCellRenderer cellRenderer = table.getCellRenderer(row, column);
                Component c = table.prepareRenderer(cellRenderer, row, column);
                preferredWidth = Math.max(preferredWidth, c.getPreferredSize().width + 20);
            }
            
            tableColumn.setPreferredWidth(preferredWidth);
        }
    }

    // --- Action Column Classes ---
    private class ActionCellRenderer extends JPanel implements TableCellRenderer {
        private JButton editBtn = new JButton("Edit");
        private JButton delBtn = new JButton("Delete");

        public ActionCellRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 10)); // Adjusted padding
            setOpaque(true);
            
            // Modern text-link style for Edit button
            editBtn.setFont(new Font(UIHelper.FONT_FAMILY, Font.BOLD, 12));
            editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            editBtn.putClientProperty(FlatClientProperties.STYLE, "background: null; foreground: #2563EB; hoverBackground: #EFF6FF; arc: 6; borderWidth: 0; focusWidth: 0; margin: 4, 10, 4, 10;");
            
            // Modern text-link style for Delete button
            delBtn.setFont(new Font(UIHelper.FONT_FAMILY, Font.BOLD, 12));
            delBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            delBtn.putClientProperty(FlatClientProperties.STYLE, "background: null; foreground: #EF4444; hoverBackground: #FEF2F2; arc: 6; borderWidth: 0; focusWidth: 0; margin: 4, 10, 4, 10;");

            add(editBtn);
            add(delBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        private JButton editBtn = new JButton("Edit");
        private JButton delBtn = new JButton("Delete");
        private Object[] currentRowData;

        public ActionCellEditor() {
            editBtn.setFont(new Font(UIHelper.FONT_FAMILY, Font.BOLD, 12));
            editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            editBtn.putClientProperty(FlatClientProperties.STYLE, "background: null; foreground: #2563EB; hoverBackground: #EFF6FF; arc: 6; borderWidth: 0; focusWidth: 0; margin: 4, 10, 4, 10;");
            
            delBtn.setFont(new Font(UIHelper.FONT_FAMILY, Font.BOLD, 12));
            delBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            delBtn.putClientProperty(FlatClientProperties.STYLE, "background: null; foreground: #EF4444; hoverBackground: #FEF2F2; arc: 6; borderWidth: 0; focusWidth: 0; margin: 4, 10, 4, 10;");
            
            panel.add(editBtn);
            panel.add(delBtn);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                if (actionHandler != null && currentRowData != null) actionHandler.onEdit(currentRowData);
            });
            delBtn.addActionListener(e -> {
                fireEditingStopped();
                if (actionHandler != null && currentRowData != null) actionHandler.onDelete(currentRowData);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            panel.setBackground(table.getSelectionBackground());
            
            currentRowData = new Object[tableModel.getColumnCount() - 1]; 
            for(int i=0; i<currentRowData.length; i++){
                currentRowData[i] = tableModel.getValueAt(row, i);
            }
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "ACTIONS";
        }
    }
}
