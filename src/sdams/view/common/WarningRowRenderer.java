package sdams.view.common;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Draws a whole table row in red when one of its cells holds a warning text,
 * e.g. "Low stock" or "Low attendance".
 *
 * @author Player J
 */
public class WarningRowRenderer extends DefaultTableCellRenderer { // EXTRA: low-stock and low-attendance highlighting

    private final int warningColumn;
    private final String warningText;

    /** Rows whose warningColumn shows warningText are drawn in red. */
    public WarningRowRenderer(int warningColumn, String warningText) {
        this.warningColumn = warningColumn;
        this.warningText = warningText;
    }

    // OOP: overriding - Swing calls this for every cell it draws
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        // The table may be sorted, so read the warning from the model's row
        int modelRow = table.convertRowIndexToModel(row);
        boolean warning = warningText.equals(table.getModel().getValueAt(modelRow, warningColumn));
        if (isSelected) {
            cell.setForeground(table.getSelectionForeground());
        } else if (warning) {
            cell.setForeground(Theme.DANGER);
        } else {
            cell.setForeground(table.getForeground());
        }
        return cell;
    }
}
