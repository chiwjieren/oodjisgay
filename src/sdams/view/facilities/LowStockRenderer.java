package sdams.view.facilities;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import sdams.view.common.Theme;

/**
 * Draws a table cell in red when its row is low on stock.
 *
 * @author Player J
 */
public class LowStockRenderer extends DefaultTableCellRenderer { // EXTRA: low-stock highlighting

    private final int levelColumn;
    private final String lowStockText;

    /** levelColumn holds the stock level text; rows showing lowStockText are drawn in red. */
    public LowStockRenderer(int levelColumn, String lowStockText) {
        this.levelColumn = levelColumn;
        this.lowStockText = lowStockText;
    }

    // OOP: overriding - Swing calls this for every cell it draws
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        // The table may be sorted, so read the stock level from the model's row
        int modelRow = table.convertRowIndexToModel(row);
        boolean lowStock = lowStockText.equals(table.getModel().getValueAt(modelRow, levelColumn));
        if (isSelected) {
            cell.setForeground(table.getSelectionForeground());
        } else if (lowStock) {
            cell.setForeground(Theme.DANGER);
        } else {
            cell.setForeground(table.getForeground());
        }
        return cell;
    }
}
