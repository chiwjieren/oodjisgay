package sdams.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Converts dates (dd/MM/yyyy) and times (HH:mm) to and from text.
 *
 * @author Player H
 */
public final class DateUtil {

    // STRICT rejects dates like 31/02/2026
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(Constants.DATE_PATTERN).withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern(Constants.TIME_PATTERN).withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
    }

    /** Parses dd/MM/yyyy. Throws DateTimeParseException if the text is wrong. */
    public static LocalDate parseDate(String text) {
        return LocalDate.parse(text, DATE_FORMAT);
    }

    /** Formats a date as dd/MM/yyyy. */
    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    /** Parses HH:mm. Throws DateTimeParseException if the text is wrong. */
    public static LocalTime parseTime(String text) {
        return LocalTime.parse(text, TIME_FORMAT);
    }

    /** Formats a time as HH:mm. */
    public static String formatTime(LocalTime time) {
        return time.format(TIME_FORMAT);
    }
}
