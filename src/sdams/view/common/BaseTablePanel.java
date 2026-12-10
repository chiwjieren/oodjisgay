package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.TableCellRenderer;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.util.Constants;

/**
 * Standard screen: title, filter bar, table and buttons.
 * A subclass gives the columns and rows and adds its own filters and buttons.
 *
 * @author Player H
 */
public abstract class BaseTablePanel extends JPanel implements Refreshable { // OOP: abstract class

    private final ReadOnlyTableModel tableModel;
    private final AcademyTable table;
    // OOP: composition - the screen is built from a filter bar, a table and a button bar
    private final FilterBar filterBar = new FilterBar(this);
    private final JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
    private final JPanel summaryBar = new JPanel(new GridLayout(1, 0, Theme.GAP, 0));
    private final JPanel bottom = new JPanel(new BorderLayout(0, Theme.GAP));
    private final JLabel countLabel = new JLabel();
    private final String itemName;
    private final String title;

    /** Builds the layout. itemName is used in "Showing 5 students". */
    protected BaseTablePanel(String title, String[] columnNames, String itemName) {
        super(new BorderLayout(Theme.GAP, Theme.GAP));
        this.itemName = itemName;
        this.title = title;
        UiHelper.pagePadding(this);

        tableModel = new ReadOnlyTableModel(columnNames); // editing is done in dialogs
        table = new AcademyTable(tableModel);
        table.setRowSorter(tableModel.createSorter()); // EXTRA: click-to-sort tables

        // Heading on top; filters, table and buttons below it; an optional side form on the left
        add(UiHelper.title(title), BorderLayout.NORTH);
        JPanel top = new JPanel(new BorderLayout(0, Theme.GAP));
        top.setOpaque(false);
        top.add(filterBar, BorderLayout.CENTER);
        summaryBar.setOpaque(false);
        top.add(summaryBar, BorderLayout.SOUTH);
        JPanel main = new JPanel(new BorderLayout(0, Theme.GAP));
        main.setOpaque(false);
        main.add(top, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(buildBottom(), BorderLayout.SOUTH);
        add(main, BorderLayout.CENTER);
    }

    /** Returns the table rows that match the lower-case keyword. */
    protected abstract List<String[]> loadRows(String keyword) throws SdamsException;

    /** Called by Clear. Subclasses reset their own extra filters here. */
    protected void clearFilters() {
    }

    /** Called when a date filter changes. Override to check them together (e.g. From before To). */
    protected void checkFilters() throws ValidationException {
    }

    /** Reloads the screen when it is shown or after a change. Screens with a side form also reload it. */
    @Override
    public void refresh() {
        reloadTable();
        table.fitColumns(); // not while typing a search, or the columns would jump around
    }

    // OOP: template method - the steps are fixed, loadRows() differs per screen
    /** Reloads only the table, e.g. when the search text or a filter changes. */
    protected final void reloadTable() {
        try {
            List<String[]> rows = loadRows(filterBar.getKeyword());
            tableModel.setRowCount(0);
            for (String[] row : rows) {
                tableModel.addRow(row);
            }
            countLabel.setText(String.format(Constants.SHOWING_FORMAT, rows.size(), itemName));
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    /** Adds a labelled filter (e.g. a combo box) next to the search box. */
    protected void addFilter(String label, JComponent component) {
        filterBar.addFilter(label, component);
    }

    /** Adds a combo filter with "All" plus one choice per value (e.g. every status). */
    protected JComboBox<String> addComboFilter(String label, Object[] values) {
        return filterBar.addComboFilter(label, values);
    }

    /** Adds a dd/mm/yyyy filter that is applied when Enter is pressed. */
    protected DateField addDateFilter(String label) {
        return filterBar.addDateFilter(label);
    }

    /** Returns true if the combo shows "All" or the same text as the value. */
    protected boolean comboMatches(JComboBox<String> box, Object value) {
        String selected = (String) box.getSelectedItem();
        return Constants.FILTER_ALL.equals(selected) || selected.equals(value.toString());
    }

    /** Adds a summary card (e.g. "Total ratings") above the table. */
    protected void addSummaryCard(SummaryCard card) {
        summaryBar.add(card);
    }

    /** Puts a form card (e.g. "Give a rating") on the left of the table. */
    protected void addSidePanel(JComponent sidePanel) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(sidePanel, BorderLayout.NORTH); // keeps the card at its natural height
        holder.add(Box.createHorizontalStrut(Theme.SIDE_PANEL_WIDTH), BorderLayout.SOUTH); // at least this wide
        add(holder, BorderLayout.WEST);
    }

    /** Puts an extra part (e.g. a second small table) under the main table. */
    protected void addBelowTable(JComponent component) {
        bottom.add(component, BorderLayout.SOUTH);
    }

    /** Draws every cell with this renderer, e.g. to colour some rows. */
    protected void setCellRenderer(TableCellRenderer renderer) {
        table.setDefaultRenderer(Object.class, renderer);
    }

    /** Adds a button to the bar under the table. */
    protected JButton addButton(JButton button) {
        buttonBar.add(button);
        return button;
    }

    /** Adds a Print button that prints the table as it is shown, with the screen title on top. */
    protected void addPrintButton() {
        JButton printButton = addButton(Theme.plainButton(Constants.BUTTON_PRINT));
        printButton.addActionListener(e -> TablePrinter.print(this, table, title));
    }

    /** Runs the action when a row is double-clicked. */
    protected void onDoubleClick(Runnable action) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
                    action.run();
                }
            }
        });
    }

    /** Returns true if any cell of the row contains the lower-case keyword. */
    protected boolean rowContains(String[] row, String keyword) {
        for (String cell : row) {
            if (cell.toLowerCase().contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /** Returns the ID (first column) of the selected row, or null if nothing is selected. */
    protected String getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            UiHelper.showError(this, Constants.MSG_SELECT_ROW);
            return null;
        }
        // The table may be sorted, so convert to the model's row number
        int modelRow = table.convertRowIndexToModel(viewRow);
        return (String) tableModel.getValueAt(modelRow, 0);
    }

    private JPanel buildBottom() {
        bottom.setOpaque(false);
        buttonBar.setOpaque(false);
        UiHelper.alignLeft(buttonBar);
        countLabel.setForeground(Theme.MUTED_TEXT);
        bottom.add(buttonBar, BorderLayout.WEST);
        bottom.add(countLabel, BorderLayout.EAST);
        return bottom;
    }
}
