package sdams.view.common;

import javax.swing.table.DefaultTableModel;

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
}
