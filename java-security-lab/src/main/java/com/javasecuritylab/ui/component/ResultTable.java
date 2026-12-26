package com.javasecuritylab.ui.component;

import com.javasecuritylab.ui.theme.DarkTheme;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Tableau en lecture seule ; la valeur complète d'une cellule est visible au survol. */
public class ResultTable extends JScrollPane {
    private final DefaultTableModel model;
    private final JTable table;

    public ResultTable(int visibleRows, String... columns) {
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setBackground(DarkTheme.SURFACE);
        table.setForeground(DarkTheme.TEXT);
        table.setGridColor(DarkTheme.BORDER);
        table.setSelectionBackground(DarkTheme.PURPLE);
        table.setSelectionForeground(DarkTheme.TEXT);
        table.getTableHeader().setBackground(DarkTheme.FIELD);
        table.getTableHeader().setForeground(DarkTheme.TEXT);
        var renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(value);
                String text = value == null ? "" : value.toString();
                setToolTipText(text.isEmpty() || text.startsWith("<html") ? null : text);
            }
        };
        renderer.putClientProperty("html.disable", Boolean.TRUE);
        table.setDefaultRenderer(Object.class, renderer);
        setViewportView(table);
        getViewport().setBackground(DarkTheme.SURFACE);
        setPreferredSize(new Dimension(600, 28 + visibleRows * 26));
    }

    public void setRows(List<String[]> rows) {
        model.setRowCount(0);
        rows.forEach(model::addRow);
    }

    public String selectedValue(int column) {
        int row = table.getSelectedRow();
        return row < 0 ? "" : String.valueOf(model.getValueAt(row, column));
    }
}
