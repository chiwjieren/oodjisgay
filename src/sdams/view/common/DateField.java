package sdams.view.common;

import java.time.LocalDate;
import javax.swing.JTextField;
import sdams.exception.ValidationException;
import sdams.util.Validator;

/**
 * A dd/mm/yyyy filter box. The date is read only when Enter is pressed,
 * so half-typed text never shows an error while the user types elsewhere.
 *
 * @author Player H
 */
public class DateField extends JTextField { // OOP: inheritance - a text field that remembers its date

    private static final int COLUMNS = 8;

    private final String label;
    private LocalDate date; // the last valid date, or null for no filter

    /** Creates an empty filter box. label is used in error messages. */
    public DateField(String label) {
        super(COLUMNS);
        this.label = label;
        setToolTipText("dd/mm/yyyy, then press Enter");
    }

    /** Reads the typed text. Empty text means no filter. */
    public void readDate() throws ValidationException {
        date = Validator.optionalDate(label, getText());
    }

    /** Returns the last valid date, or null for no filter. */
    public LocalDate getDate() {
        return date;
    }

    /** Empties the box and removes the filter. */
    public void clear() {
        setText("");
        date = null;
    }
}
