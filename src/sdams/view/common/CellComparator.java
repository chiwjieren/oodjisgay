package sdams.view.common;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Comparator;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * Sorts table cells the way people expect: dates by date, numbers by value, the rest as text.
 * Every cell is stored as text, so without this "10" would come before "9".
 *
 * @author Player H
 */
public class CellComparator implements Comparator<String> { // OOP: interface - Swing's sorter calls compare()

    private static final String MONEY_PREFIX = "RM ";
    private static final String THOUSANDS_SEPARATOR = ",";

    @Override
    public int compare(String first, String second) {
        LocalDate firstDate = toDate(first);
        LocalDate secondDate = toDate(second);
        if (firstDate != null && secondDate != null) {
            return firstDate.compareTo(secondDate);
        }
        Double firstNumber = toNumber(first);
        Double secondNumber = toNumber(second);
        if (firstNumber != null && secondNumber != null) {
            return firstNumber.compareTo(secondNumber);
        }
        return first.compareToIgnoreCase(second);
    }

    // Returns the date for dd/mm/yyyy text, or null if the text is not a date
    private LocalDate toDate(String text) {
        try {
            return DateUtil.parseDate(text);
        } catch (DateTimeException e) {
            return null; // not a date, so it is compared as a number or as text
        }
    }

    // Returns the number for text like "12", "RM 1,200.00" or "67%", or null if it is not a number
    private Double toNumber(String text) {
        String clean = text.replace(MONEY_PREFIX, "").replace(Constants.PERCENT_SIGN, "")
               .replace(THOUSANDS_SEPARATOR, "");
        try {
            return Double.valueOf(clean.trim());
        } catch (NumberFormatException e) {
            return null; // not a number, so it is compared as text
        }
    }
}
