package com.einventory.ui.components;

import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Shared styling helpers for JTables and form inputs to keep screens crisp and readable.
 */
public final class TableStyler {
    private TableStyler() {
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.PRIMARY_SOFT);
        table.setSelectionForeground(Theme.PRIMARY_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.BG_SUBTLE);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setFont(Theme.FONT_SMALL_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        DefaultTableCellRenderer padRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                    lbl.setForeground(Theme.TEXT_PRIMARY);
                }
                return lbl;
            }
        };
        table.setDefaultRenderer(Object.class, padRenderer);
    }

    /**
     * Cell renderer that colors semantic status text (In Stock, Low Stock, Out of Stock, Active, etc.).
     */
    public static DefaultTableCellRenderer statusCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setFont(Theme.FONT_SMALL_BOLD);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                String text = val == null ? "" : val.toString();
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                }
                String lower = text.toLowerCase();
                if (lower.contains("out") || lower.contains("disabled") || lower.contains("inactive") || lower.contains("refund")) {
                    lbl.setForeground(Theme.DANGER);
                } else if (lower.contains("low") || lower.contains("processing") || lower.contains("shipped") || lower.contains("scheduled")) {
                    lbl.setForeground(Theme.WARNING);
                } else if (lower.contains("in stock") || lower.contains("active") || lower.contains("completed") || lower.contains("enabled")) {
                    lbl.setForeground(Theme.SUCCESS);
                } else {
                    lbl.setForeground(Theme.PRIMARY);
                }
                return lbl;
            }
        };
    }

    public static void styleTextField(JTextField field) {
        field.setFont(Theme.FONT_BODY);
        field.setForeground(Theme.TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_STRONG, 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }
}
