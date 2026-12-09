package sdams.view.common;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableModel;

/**
 * The table every screen uses, so they all look the same.
 *
 * @author Player H
 */
public class AcademyTable extends JTable { // OOP: inheritance - a JTable with our style

    private static final int MAX_COLUMN_WIDTH = 240; // a long comment can't squeeze the other columns

    /** Creates a styled table for the given rows. */
    public AcademyTable(TableModel model) {
        super(model);
        setRowHeight(Theme.TABLE_ROW_HEIGHT);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setDefaultRenderer(Object.class, new StatusCellRenderer());
        setFillsViewportHeight(true); // white down to the bottom, even with few rows
        getTableHeader().setFont(Theme.LABEL_FONT);
        getTableHeader().setForeground(Theme.SURFACE);
    }

    /** Makes each column as wide as its longest text, so names aren't cut off. */
    public void fitColumns() {
        for (int column = 0; column < getColumnCount(); column++) {
            int width = getFontMetrics(Theme.LABEL_FONT).stringWidth(getColumnName(column)) + Theme.PADDING;
            for (int row = 0; row < getRowCount(); row++) {
                Component cell = prepareRenderer(getCellRenderer(row, column), row, column);
                width = Math.max(width, cell.getPreferredSize().width);
            }
            getColumnModel().getColumn(column).setPreferredWidth(Math.min(width, MAX_COLUMN_WIDTH));
        }
    }
}
