package sdams.view.common;

import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableModel;
import sdams.util.Constants;

/**
 * The table every screen uses, so they all look the same.
 * The row under the mouse is shaded, and an empty table says so.
 *
 * @author Player H
 */
public class AcademyTable extends JTable { // OOP: inheritance - a JTable with our style

    private static final int MAX_COLUMN_WIDTH = 240; // a long comment can't squeeze the other columns
    private static final String OPEN_ROW = "openRow";

    private int hoverRow = -1; // -1 means the mouse is not over a row
    private String emptyText = Constants.MSG_EMPTY_TABLE;

    /** Creates a styled table for the given rows. */
    public AcademyTable(TableModel model) {
        super(model);
        setRowHeight(Theme.TABLE_ROW_HEIGHT);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setDefaultRenderer(Object.class, new StatusCellRenderer());
        setFillsViewportHeight(true); // white down to the bottom, even with few rows
        getTableHeader().setFont(Theme.LABEL_FONT);
        getTableHeader().setForeground(Theme.SURFACE);
        MouseAdapter hoverTracker = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setHoverRow(rowAtPoint(e.getPoint()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setHoverRow(-1);
            }
        };
        addMouseMotionListener(hoverTracker);
        addMouseListener(hoverTracker);
    }

    /** Sets the text shown when the table has no rows, e.g. "No bookings to show." */
    public void setEmptyText(String emptyText) {
        this.emptyText = emptyText;
        repaint();
    }

    /** Runs the action when a row is double-clicked, or when Enter is pressed on a selected row. */
    public void onOpenRow(Runnable action) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && rowAtPoint(e.getPoint()) >= 0) {
                    action.run();
                }
            }
        });
        // Enter normally moves to the next row; here it opens the row, like a double-click
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), OPEN_ROW);
        getActionMap().put(OPEN_ROW, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (getSelectedRow() >= 0) {
                    action.run();
                }
            }
        });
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

    // OOP: overriding - after the rows are drawn, shade the one under the mouse or explain an empty table
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getRowCount() > 0) {
            // A see-through shade on top, because one renderer draws every cell and must not keep the colour
            if (hoverRow >= 0 && hoverRow < getRowCount() && !isRowSelected(hoverRow)) {
                Rectangle row = getCellRect(hoverRow, 0, true);
                graphics.setColor(Theme.HOVER_ROW);
                graphics.fillRect(0, row.y, getWidth(), row.height);
            }
            return;
        }
        Graphics2D g = BeltArt.smooth(graphics);
        g.setFont(Theme.BODY_FONT);
        g.setColor(Theme.MUTED_TEXT);
        FontMetrics metrics = g.getFontMetrics();
        int x = (getWidth() - metrics.stringWidth(emptyText)) / 2;
        g.drawString(emptyText, Math.max(x, Theme.PADDING), Theme.PADDING * 2);
        g.dispose();
    }

    private void setHoverRow(int row) {
        if (row != hoverRow) {
            hoverRow = row;
            repaint();
        }
    }
}
