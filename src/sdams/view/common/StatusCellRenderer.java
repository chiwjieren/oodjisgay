package sdams.view.common;

import java.awt.Color;
import java.awt.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Draws table cells with more space, and a small coloured dot next to each status.
 *
 * @author Player H
 */
public class StatusCellRenderer extends DefaultTableCellRenderer { // OOP: inheritance

    // Only these columns get a dot, so a comment like "Good" stays plain text
    private static final List<String> STATUS_COLUMNS =
            List.of("Status", "Condition", "Stock level", "Attendance");
    private static final Map<String, Color> STATUS_COLORS = new HashMap<>(); // OOP: collections

    static {
        addColor(Theme.STATUS_GREEN, "OPEN", "BOOKED", "PAID", "PRESENT", "RESOLVED", "Active", "Good", "New",
                "In stock");
        addColor(Theme.STATUS_ORANGE, "FULL", "UNPAID", "LATE", "IN_PROGRESS", "Worn");
        addColor(Theme.RED, "CANCELLED", "FAILED", "ABSENT", "REPORTED", "Damaged", "Low stock");
        addColor(Theme.STATUS_GREY, "COMPLETED", "REFUNDED", "Inactive");
    }

    private static void addColor(Color color, String... texts) {
        for (String text : texts) {
            STATUS_COLORS.put(text, color);
        }
    }

    // OOP: overriding - Swing calls this for every cell it draws
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, Theme.CELL_PADDING, 0, Theme.CELL_PADDING));
        setIconTextGap(Theme.CELL_PADDING);
        setIcon(null); // the same label draws every cell, so remove the last cell's dot
        Color color = STATUS_COLORS.get(String.valueOf(value));
        if (color != null && STATUS_COLUMNS.contains(table.getColumnName(column))) {
            setIcon(new DotIcon(color));
        }
        return this;
    }
}
