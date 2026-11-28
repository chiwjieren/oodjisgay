package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import sdams.exception.SdamsException;

/**
 * A role's home screen: summary cards and one small table.
 * Each role's dashboard fills in the cards and the rows.
 *
 * @author Player H
 */
public abstract class DashboardPanel extends JPanel implements Refreshable { // EXTRA: role dashboards

    private static final String TITLE = "Dashboard";

    private final JPanel cardBar = new JPanel(new GridLayout(1, 0, Theme.GAP, 0));
    private final ReadOnlyTableModel tableModel;

    /** Builds the layout. tableTitle is shown above the table, e.g. "Upcoming classes". */
    protected DashboardPanel(String tableTitle, String[] columnNames) {
        super(new BorderLayout(0, Theme.GAP));
        UiHelper.pagePadding(this);
        tableModel = new ReadOnlyTableModel(columnNames);
        JTable table = new JTable(tableModel);
        table.setRowHeight(Theme.TABLE_ROW_HEIGHT);
        table.setRowSorter(tableModel.createSorter()); // EXTRA: click-to-sort tables

        // Title, then cards, then the table title, each at its natural height
        cardBar.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout(0, Theme.GAP));
        top.setOpaque(false);
        top.add(UiHelper.title(TITLE), BorderLayout.NORTH);
        top.add(cardBar, BorderLayout.CENTER);
        top.add(UiHelper.fieldLabel(tableTitle), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /** Fills in the card values and returns the table rows. */
    protected abstract List<String[]> loadSummary() throws SdamsException;

    /** Adds a summary card and returns it, so its value can be set later. */
    protected SummaryCard addCard(String label) {
        SummaryCard card = new SummaryCard(label);
        cardBar.add(card);
        return card;
    }

    // OOP: template method - the steps are fixed, loadSummary() differs per role
    @Override
    public void refresh() {
        try {
            List<String[]> rows = loadSummary();
            tableModel.setRowCount(0);
            for (String[] row : rows) {
                tableModel.addRow(row);
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
