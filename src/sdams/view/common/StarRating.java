package sdams.view.common;

import java.awt.Font;
import java.util.Locale;
import sdams.util.Constants;

/**
 * Turns an average score into text like "4.2 ★★★★☆".
 *
 * @author Player J
 */
public final class StarRating { // EXTRA: average rating with stars

    private static final char FULL_STAR = '★';
    private static final char EMPTY_STAR = '☆';
    private static final String AVERAGE_FORMAT = "%.1f";
    private static final String OUT_OF_FIVE = " / " + Constants.MAX_SCORE;
    private static final String NO_RATINGS = "No ratings yet";

    private StarRating() {
    }

    /** Returns e.g. "4.2 ★★★★☆", or "4.2 / 5" if the font can't draw stars. */
    public static String format(double average, Font font) {
        if (average == 0) {
            return NO_RATINGS; // scores start at 1, so an average of 0 means there are none
        }
        String text = String.format(Locale.ROOT, AVERAGE_FORMAT, average); // always 4.5, never 4,5
        // Some fonts on some machines have no star symbol, so fall back to plain text
        if (!font.canDisplay(FULL_STAR) || !font.canDisplay(EMPTY_STAR)) {
            return text + OUT_OF_FIVE;
        }
        StringBuilder stars = new StringBuilder(text + " ");
        int fullStars = (int) average; // whole stars only, so 4.5 never looks like a perfect 5
        for (int i = 1; i <= Constants.MAX_SCORE; i++) {
            if (i <= fullStars) {
                stars.append(FULL_STAR);
            } else {
                stars.append(EMPTY_STAR);
            }
        }
        return stars.toString();
    }
}
