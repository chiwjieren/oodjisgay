package sdams.model.interfaces;

/**
 * A report row that can be exported to a CSV file.
 *
 * @author Player H
 */
public interface Reportable { // OOP: interface

    /** Returns the values of this row, one per column. */
    String[] toReportRow();
}
