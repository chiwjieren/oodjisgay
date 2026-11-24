package sdams.util;

import java.util.List;

/**
 * Makes the next ID for a file, e.g. U007 after U006.
 *
 * @author Player H
 */
public final class IdGenerator {

    // Up to 9 digits always fits in an int
    private static final String NUMBER_PATTERN = "\\d{1,9}";

    private IdGenerator() {
    }

    /** Returns prefix + (highest existing number + 1), padded to 3 digits. */
    public static String nextId(String prefix, List<String> existingIds) { // OOP: static method
        int highest = 0;
        for (String id : existingIds) {
            if (id.startsWith(prefix)) {
                String digits = id.substring(prefix.length());
                if (digits.matches(NUMBER_PATTERN)) {
                    highest = Math.max(highest, Integer.parseInt(digits));
                }
            }
        }
        return String.format(Constants.ID_FORMAT, prefix, highest + 1);
    }
}
