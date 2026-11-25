package sdams.util;

import java.util.Locale;

/**
 * Formats money amounts with two decimals.
 *
 * @author Player H
 */
public final class MoneyUtil {

    private static final String AMOUNT_FORMAT = "%.2f";
    private static final String CURRENCY = "RM ";

    private MoneyUtil() {
    }

    /** Returns the amount as text for the files, e.g. 50.00. Always uses a dot. */
    public static String formatAmount(double amount) {
        // Locale.ROOT stops some computers writing 50,00
        return String.format(Locale.ROOT, AMOUNT_FORMAT, amount);
    }

    /** Returns the amount for the screen, e.g. RM 50.00. */
    public static String formatMoney(double amount) {
        return CURRENCY + formatAmount(amount);
    }
}
