package sdams.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import sdams.exception.ValidationException;

/**
 * Checks user input. Every method returns the clean value or throws
 * ValidationException with the field name and a clear message.
 *
 * @author Player H
 */
public final class Validator { // OOP: final class with static methods

    private static final String NAME_PATTERN = "[A-Za-z][A-Za-z .'/-]*";
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private static final String AMOUNT_PATTERN = "\\d+(\\.\\d{1,2})?";

    private Validator() {
    }

    /** Required text: not empty after trimming and no | character. */
    public static String requireText(String field, String value) throws ValidationException {
        String text = optionalText(field, value);
        if (text.isEmpty()) {
            throw new ValidationException(field, Constants.MSG_REQUIRED);
        }
        return text;
    }

    /** Optional text: may be empty, but still no | character. */
    public static String optionalText(String field, String value) throws ValidationException {
        String text = "";
        if (value != null) {
            text = value.trim();
        }
        if (text.contains(Constants.DELIMITER)) {
            throw new ValidationException(field, Constants.MSG_NO_PIPE);
        }
        return text;
    }

    /** A person's name: letters, spaces and . ' / - only. */
    public static String requireName(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        if (!text.matches(NAME_PATTERN)) {
            throw new ValidationException(field, Constants.MSG_NAME);
        }
        return text;
    }

    /** A username: 4 to 20 characters, no spaces. Uniqueness is checked by UserService. */
    public static String requireUsername(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        if (text.contains(" ") || text.length() < Constants.MIN_USERNAME_LENGTH
                || text.length() > Constants.MAX_USERNAME_LENGTH) {
            throw new ValidationException(field, Constants.MSG_USERNAME_FORMAT);
        }
        return text;
    }

    /** A password: at least 6 characters. Not trimmed, spaces count. */
    public static String requirePassword(String field, String value) throws ValidationException {
        if (value == null || value.length() < Constants.MIN_PASSWORD_LENGTH) {
            throw new ValidationException(field, Constants.MSG_PASSWORD);
        }
        return value;
    }

    /** A basic email address like name@example.com. */
    public static String requireEmail(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        if (!text.matches(EMAIL_PATTERN)) {
            throw new ValidationException(field, Constants.MSG_EMAIL);
        }
        return text;
    }

    /** A phone number: digits only, 9 to 12 of them. */
    public static String requirePhone(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        String pattern = "\\d{" + Constants.MIN_PHONE_DIGITS + "," + Constants.MAX_PHONE_DIGITS + "}";
        if (!text.matches(pattern)) {
            throw new ValidationException(field, Constants.MSG_PHONE);
        }
        return text;
    }

    /** A real calendar date in dd/mm/yyyy. */
    public static LocalDate requireDate(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        try {
            return DateUtil.parseDate(text);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field, Constants.MSG_DATE);
        }
    }

    /** An optional date filter: empty gives null, otherwise it must be a real dd/mm/yyyy date. */
    public static LocalDate optionalDate(String field, String value) throws ValidationException {
        if (optionalText(field, value).isEmpty()) {
            return null;
        }
        return requireDate(field, value);
    }

    /** A 24-hour time in hh:mm. */
    public static LocalTime requireTime(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        try {
            return DateUtil.parseTime(text);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field, Constants.MSG_TIME);
        }
    }

    /** The end time must be later than the start time. */
    public static void requireEndAfterStart(String field, LocalTime start, LocalTime end)
            throws ValidationException {
        if (!end.isAfter(start)) {
            throw new ValidationException(field, Constants.MSG_END_TIME);
        }
    }

    // OOP: overloading - same check, with or without a range
    /** A whole number that is 0 or more. */
    public static int requireWholeNumber(String field, String value) throws ValidationException {
        int number = parseWholeNumber(field, value, Constants.MSG_WHOLE_NUMBER);
        if (number < 0) {
            throw new ValidationException(field, Constants.MSG_WHOLE_NUMBER);
        }
        return number;
    }

    /** A whole number above 0, e.g. capacity. */
    public static int requirePositiveNumber(String field, String value) throws ValidationException {
        int number = parseWholeNumber(field, value, Constants.MSG_POSITIVE_NUMBER);
        if (number <= 0) {
            throw new ValidationException(field, Constants.MSG_POSITIVE_NUMBER);
        }
        return number;
    }

    /** A whole number between min and max (inclusive). */
    public static int requireWholeNumber(String field, String value, int min, int max)
            throws ValidationException {
        String message = String.format(Constants.MSG_WHOLE_NUMBER_RANGE, min, max);
        int number = parseWholeNumber(field, value, message);
        if (number < min || number > max) {
            throw new ValidationException(field, message);
        }
        return number;
    }

    /** A money amount: not negative, at most two decimals. */
    public static double requireAmount(String field, String value) throws ValidationException {
        String text = requireText(field, value);
        if (!text.matches(AMOUNT_PATTERN)) {
            throw new ValidationException(field, Constants.MSG_AMOUNT);
        }
        return Double.parseDouble(text);
    }

    /** A combo box choice must not be empty. */
    public static void requireSelected(String field, Object value) throws ValidationException {
        if (value == null) {
            throw new ValidationException(field, Constants.MSG_CHOOSE);
        }
    }

    private static int parseWholeNumber(String field, String value, String message)
            throws ValidationException {
        String text = requireText(field, value);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field, message);
        }
    }
}
