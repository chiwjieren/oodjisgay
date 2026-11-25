package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import sdams.exception.SdamsException;
import sdams.util.Constants;

/**
 * Standard screen: title, search bar, table and buttons.
 * A subclass gives the columns and rows and adds its own buttons.
 *
 * @author Player H
 */
public abstract class BaseTablePanel extends JPanel implements Refreshable { // OOP: abstract class

    /** First choice of every combo filter. */
    protected static final String ALL = "All";

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(Theme.SEARCH_COLUMNS);
    private final JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
    private final JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
    private final JPanel summaryBar = new JPanel(new GridLayout(1, 0, Theme.GAP, 0));
    private final List<JComboBox<String>> comboFilters = new ArrayList<>();
    private final JLabel countLabel = new JLabel();
    private final String itemName;

    /** Builds the layout. itemName is used in "Showing 5 students". */
    protected BaseTablePanel(String title, String subtitle, String[] columnNames, String itemName) {
        super(new BorderLayout(Theme.GAP, Theme.GAP));
        this.itemName = itemName;
        UiHelper.pagePadding(this);

        // Cells can't be typed in; editing is done in dialogs
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(Theme.TABLE_ROW_HEIGHT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(new TableRowSorter<>(tableModel)); // EXTRA: click-to-sort tables

        // Heading on top; filters, table and buttons below it; an optional side form on the left
        add(UiHelper.heading(title, subtitle), BorderLayout.NORTH);
        JPanel main = new JPanel(new BorderLayout(0, Theme.GAP));
        main.setOpaque(false);
        main.add(buildTop(), BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(buildBottom(), BorderLayout.SOUTH);
        add(main, BorderLayout.CENTER);
    }

    /** Returns the table rows that match the lower-case keyword. */
    protected abstract List<String[]> loadRows(String keyword) throws SdamsException;

    /** Called by Clear. Subclasses reset their own filters here. */
    protected void clearFilters() {
    }

    /** Reloads the screen when it is shown or after a change. Screens with a side form also reload it. */
    @Override
    public void refresh() {
        reloadTable();
    }

    // OOP: template method - the steps are fixed, loadRows() differs per screen
    /** Reloads only the table, e.g. when the search text or a filter changes. */
    protected final void reloadTable() {
        try {
            List<String[]> rows = loadRows(searchField.getText().trim().toLowerCase());
            tableModel.setRowCount(0);
            for (String[] row : rows) {
                tableModel.addRow(row);
            }
            countLabel.setText("Showing " + rows.size() + " " + itemName);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    /** Adds a labelled filter (e.g. a role combo box) next to the search box. */
    protected void addFilter(String label, JComponent component) {
        JPanel block = new JPanel(new GridLayout(2, 1));
        block.setOpaque(false);
        block.add(UiHelper.fieldLabel(label));
        block.add(component);
        // Insert before the Clear button, which is always last
        filterBar.add(block, filterBar.getComponentCount() - 1);
    }

    /** Adds a combo filter with "All" plus one choice per value (e.g. every status). */
    protected JComboBox<String> addComboFilter(String label, Object[] values) {
        JComboBox<String> box = new JComboBox<>();
        box.addItem(ALL);
        for (Object value : values) {
            box.addItem(value.toString());
        }
        addFilter(label, box);
        comboFilters.add(box);
        box.addActionListener(e -> reloadTable());
        return box;
    }

    /** Returns true if the combo shows "All" or the same text as the value. */
    protected boolean comboMatches(JComboBox<String> box, Object value) {
        String selected = (String) box.getSelectedItem();
        return ALL.equals(selected) || selected.equals(value.toString());
    }

    /** Adds a summary card (e.g. "Total ratings") above the table. */
    protected void addSummaryCard(SummaryCard card) {
        summaryBar.add(card);
    }

    /** Puts a form card (e.g. "Make a payment") on the left of the table. */
    protected void addSidePanel(JComponent sidePanel) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(sidePanel, BorderLayout.NORTH); // keeps the card at its natural height
        add(holder, BorderLayout.WEST);
    }

    /** Adds a button to the bar under the table. */
    protected JButton addButton(JButton button) {
        buttonBar.add(button);
        return button;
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

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(0, Theme.GAP));
        top.setOpaque(false);

        filterBar.setOpaque(false);
        JPanel searchBlock = new JPanel(new GridLayout(2, 1));
        searchBlock.setOpaque(false);
        searchBlock.add(UiHelper.fieldLabel("Search"));
        searchBlock.add(searchField);
        filterBar.add(searchBlock);
        JButton clearButton = Theme.plainButton("Clear");
        clearButton.addActionListener(e -> clearAll());
        filterBar.add(clearButton);
        top.add(filterBar, BorderLayout.CENTER);
        summaryBar.setOpaque(false);
        top.add(summaryBar, BorderLayout.SOUTH);

        // Search while typing
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                reloadTable();
            }
        });
        return top;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        buttonBar.setOpaque(false);
        countLabel.setForeground(Theme.MUTED_TEXT);
        bottom.add(buttonBar, BorderLayout.WEST);
        bottom.add(countLabel, BorderLayout.EAST);
        return bottom;
    }

    private void clearAll() {
        searchField.setText("");
        for (JComboBox<String> box : comboFilters) {
            box.setSelectedIndex(0);
        }
        clearFilters();
        reloadTable();
    }
}
