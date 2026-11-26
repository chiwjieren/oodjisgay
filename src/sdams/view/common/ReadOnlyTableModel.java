package sdams.view.common;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Table data that can't be typed into. Changes are made through forms and dialogs.
 *
 * @author Player H
 */
public class ReadOnlyTableModel extends DefaultTableModel { // OOP: inheritance

    /** Creates an empty table with these column names. */
    public ReadOnlyTableModel(String[] columnNames) {
        super(columnNames, 0);
    }

    // OOP: overriding - every cell is read-only
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    // EXTRA: click-to-sort tables - dates and numbers sort by value, not as text
    /** Returns a sorter for this table that the user drives by clicking column headers. */
    public TableRowSorter<ReadOnlyTableModel> createSorter() {
        TableRowSorter<ReadOnlyTableModel> sorter = new TableRowSorter<>(this);
        for (int column = 0; column < getColumnCount(); column++) {
            sorter.setComparator(column, new CellComparator());
        }
        return sorter;
    }
}
