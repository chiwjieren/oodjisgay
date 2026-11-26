package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import sdams.exception.SdamsException;
import sdams.model.enums.MenuItem;

/**
 * A role's home screen: summary cards, quick-action buttons and one small table.
 * Each role's dashboard fills in the cards and the rows.
 *
 * @author Player H
 */
public abstract class DashboardPanel extends JPanel implements Refreshable { // EXTRA: role dashboards

    private static final String TITLE = "Dashboard";
    private static final String SUBTITLE = "Summary for your role.";
    private static final String QUICK_ACTIONS = "Quick actions";

    private final JPanel cardBar = new JPanel(new GridLayout(1, 0, Theme.GAP, 0));
    private final JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
    private final ReadOnlyTableModel tableModel;

    /** Builds the layout. tableTitle is shown above the table, e.g. "Upcoming classes". */
    protected DashboardPanel(String tableTitle, String[] columnNames) {
        super(new BorderLayout(0, Theme.GAP));
        UiHelper.pagePadding(this);
        tableModel = new ReadOnlyTableModel(columnNames);
        JTable table = new JTable(tableModel);
        table.setRowHeight(Theme.TABLE_ROW_HEIGHT);
        table.setRowSorter(tableModel.createSorter()); // EXTRA: click-to-sort tables

        cardBar.setOpaque(false);
        actionBar.setOpaque(false);
        actionBar.add(UiHelper.fieldLabel(QUICK_ACTIONS));
        // Heading, then cards, then quick actions and the table title, each at its natural height
        JPanel lower = new JPanel(new BorderLayout(0, Theme.GAP));
        lower.setOpaque(false);
        lower.add(actionBar, BorderLayout.NORTH);
        lower.add(UiHelper.fieldLabel(tableTitle), BorderLayout.SOUTH);
        JPanel top = new JPanel(new BorderLayout(0, Theme.GAP));
        top.setOpaque(false);
        top.add(UiHelper.heading(TITLE, SUBTITLE), BorderLayout.NORTH);
        top.add(cardBar, BorderLayout.CENTER);
        top.add(lower, BorderLayout.SOUTH);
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

    /** Adds a button that opens another screen of this role. */
    protected void addQuickAction(MenuItem item) {
        JButton button = Theme.plainButton(item.getDisplayName());
        button.addActionListener(e -> openScreen(item));
        actionBar.add(button);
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

    private void openScreen(MenuItem item) {
        MainFrame frame = (MainFrame) SwingUtilities.getWindowAncestor(this);
        frame.showScreen(item);
    }
}
