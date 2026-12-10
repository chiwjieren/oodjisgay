package sdams.view.common;

import java.awt.Component;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.JTable;
import sdams.util.Constants;

/**
 * Prints a table with Java's own printing, so no library is needed.
 * The computer's print dialog opens, where "Microsoft Print to PDF" also saves a PDF.
 *
 * @author Player H
 */
public final class TablePrinter { // EXTRA: print reports

    private TablePrinter() {
    }

    /** Prints the rows as they are shown (filtered and sorted), with a heading and page numbers. */
    public static void print(Component parent, JTable table, String heading) {
        if (table.getRowCount() == 0) {
            UiHelper.showError(parent, Constants.MSG_NOTHING_TO_PRINT);
            return;
        }
        try {
            // FIT_WIDTH shrinks wide tables so every column fits on the page
            table.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(heading),
                    new MessageFormat(Constants.PRINT_FOOTER));
        } catch (PrinterException e) {
            UiHelper.showError(parent, Constants.MSG_PRINT_FAILED);
        }
    }
}
