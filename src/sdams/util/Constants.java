package sdams.util;

/**
 * Fixed values used across the app: file names, ID prefixes, limits and messages.
 *
 * @author Player H
 */
public final class Constants { // OOP: final class, static final fields

    private Constants() {
    }

    // Data files
    public static final String DATA_FOLDER = "data";
    public static final String USERS_FILE = "users.txt";
    public static final String CLASSES_FILE = "classes.txt";
    public static final String BOOKINGS_FILE = "bookings.txt";
    public static final String PAYMENTS_FILE = "payments.txt";
    public static final String RATINGS_FILE = "ratings.txt";
    public static final String ATTENDANCE_FILE = "attendance.txt";
    public static final String EQUIPMENT_FILE = "equipment.txt";
    public static final String PROBLEMS_FILE = "facility_problems.txt";
    public static final String[] ALL_DATA_FILES = {
        USERS_FILE, CLASSES_FILE, BOOKINGS_FILE, PAYMENTS_FILE,
        RATINGS_FILE, ATTENDANCE_FILE, EQUIPMENT_FILE, PROBLEMS_FILE
    };
    public static final String DELIMITER = "|";
    public static final String EXPORTS_FOLDER = "exports";
    public static final String CSV_EXTENSION = ".csv";
    public static final String DELIMITER_REGEX = "\\|";

    // ID prefixes
    public static final String USER_PREFIX = "U";
    public static final String CLASS_PREFIX = "CL";
    public static final String BOOKING_PREFIX = "BK";
    public static final String PAYMENT_PREFIX = "PY";
    public static final String RATING_PREFIX = "RT";
    public static final String ATTENDANCE_PREFIX = "AT";
    public static final String EQUIPMENT_PREFIX = "EQ";
    public static final String PROBLEM_PREFIX = "FP";
    public static final String ID_FORMAT = "%s%03d";

    // Formats
    public static final String DATE_PATTERN = "dd/MM/uuuu";
    public static final String TIME_PATTERN = "HH:mm";

    // Limits
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_USERNAME_LENGTH = 4;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PHONE_DIGITS = 9;
    public static final int MAX_PHONE_DIGITS = 12;
    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;
    public static final int MAX_LOGIN_ATTEMPTS = 3;
    public static final int PERCENT = 100;
    public static final int LOW_ATTENDANCE_PERCENT = 80;
    public static final int MIN_YEAR = 2000;
    public static final int MAX_YEAR = 2100;

    // Default account, created when users.txt is empty
    public static final String DEFAULT_MANAGER_USERNAME = "manager";
    public static final String DEFAULT_MANAGER_PASSWORD = "manager123";
    public static final String DEFAULT_MANAGER_NAME = "Default Manager";
    public static final String DEFAULT_MANAGER_EMAIL = "manager@sdams.com";
    public static final String DEFAULT_MANAGER_PHONE = "0123456789";

    // Form field labels (also used to show an error under the right field)
    public static final String FIELD_FULL_NAME = "Full name";
    public static final String FIELD_USERNAME = "Username";
    public static final String FIELD_PASSWORD = "Password";
    public static final String FIELD_EMAIL = "Email";
    public static final String FIELD_PHONE = "Phone";
    public static final String FIELD_CURRENT_PASSWORD = "Current password";
    public static final String FIELD_NEW_PASSWORD = "New password";
    public static final String FIELD_CONFIRM_PASSWORD = "Confirm new password";
    public static final String FIELD_ROLE = "Role";
    public static final String FIELD_STATUS = "Status";
    public static final String FIELD_DISCIPLINE = "Discipline";
    public static final String FIELD_TITLE = "Class title";
    public static final String FIELD_DATE = "Date";
    public static final String FIELD_START_TIME = "Start time";
    public static final String FIELD_END_TIME = "End time";
    public static final String FIELD_ROOM = "Room";
    public static final String FIELD_CAPACITY = "Capacity";
    public static final String FIELD_FEE = "Fee";
    public static final String FIELD_SCORE = "Score (1 to 5)";
    public static final String FIELD_QUANTITY = "Quantity";
    public static final String FIELD_MIN_STOCK = "Minimum stock level";
    public static final String FIELD_CATEGORY = "Category";
    public static final String FIELD_LOCATION = "Location";
    public static final String FIELD_DESCRIPTION = "Description";
    public static final String FIELD_FROM = "From";
    public static final String FIELD_TO = "To";
    public static final String FIELD_AMOUNT = "Amount";
    public static final String FIELD_PAYMENT_METHOD = "Payment method";
    public static final String FIELD_CURRENT_CLASS = "Current class";
    public static final String FIELD_NEW_CLASS = "New class";
    public static final String FIELD_ATTENDED_CLASS = "Attended class";
    public static final String FIELD_INSTRUCTOR = "Instructor";
    public static final String FIELD_COMMENT = "Comment";
    public static final String FIELD_CLASS = "Class";
    public static final String FIELD_STUDENT = "Student";
    public static final String FIELD_NAME = "Name";
    public static final String FIELD_CONDITION = "Condition";
    public static final String FIELD_PROBLEM = "Problem";
    public static final String FIELD_ASSIGNED_TO = "Assigned to";
    public static final String FIELD_REMARKS = "Remarks";
    public static final String FIELD_VIEW = "View";
    public static final String FIELD_SUMMARISE_BY = "Summarise by";
    public static final String LABEL_SEARCH = "Search";
    public static final String FILTER_ALL = "All";

    // Buttons used on several screens
    public static final String BUTTON_CLEAR = "Clear";
    public static final String BUTTON_PRINT = "Print";
    public static final String BUTTON_APPLY = "Apply";
    public static final String PRINT_FOOTER = "Page {0}"; // {0} becomes the page number
    public static final String PERCENT_SIGN = "%";
    public static final String BUTTON_EDIT = "Edit";
    public static final String BUTTON_DELETE = "Delete";
    public static final String BUTTON_EXPORT = "Export to Excel";
    public static final String SHOWING_FORMAT = "Showing %d %s";
    public static final String FIELD_MONTH = "Month";
    public static final String FIELD_YEAR = "Year";

    // Messages (pack section 7)
    public static final String MSG_REQUIRED = "This field is required.";
    public static final String MSG_NO_PIPE = "The character | is not allowed.";
    public static final String MSG_NAME = "Enter a valid name.";
    public static final String MSG_USERNAME_FORMAT = "Username must be 4 to 20 characters with no spaces.";
    public static final String MSG_USERNAME_TAKEN = "This username is already used.";
    public static final String MSG_PASSWORD = "Password must have at least 6 characters.";
    public static final String MSG_EMAIL = "Enter a valid email address.";
    public static final String MSG_PHONE = "Enter a valid phone number.";
    public static final String MSG_DATE = "Enter the date as dd/mm/yyyy.";
    public static final String MSG_TIME = "Enter the time as hh:mm.";
    public static final String MSG_END_TIME = "End time must be after start time.";
    public static final String MSG_WHOLE_NUMBER = "Enter a whole number that is 0 or more.";
    public static final String MSG_POSITIVE_NUMBER = "Enter a whole number greater than 0.";
    public static final String MSG_WHOLE_NUMBER_RANGE = "Enter a whole number from %d to %d.";
    public static final String MSG_AMOUNT = "Enter a valid amount.";
    public static final String MSG_CHOOSE = "Please choose an option.";
    public static final String MSG_SCORE = "Score must be from 1 to 5.";
    public static final String MSG_DATE_RANGE = "The From date must be on or before the To date.";
    public static final String MSG_CONFIRM_DELETE = "Delete this record?";
    public static final String MSG_CONFIRM_DEACTIVATE = "Delete this record?\nThe account will be set to Inactive "
            + "so its history is kept, and it can no longer log in.";
    public static final String MSG_CLASS_IN_PAST = "A class can't be scheduled in the past.";
    public static final String MSG_CLASS_ALREADY_CANCELLED = "This class is already cancelled and can't be changed.";
    public static final String MSG_CLASS_COMPLETED = "This class is completed. It has already taken place, "
            + "so it can't be changed.";
    public static final String MSG_TITLE_DISCIPLINE = "Choose a class title that matches the discipline.";
    public static final String MSG_CAPACITY_BELOW_BOOKED = "Capacity can't be less than the %d students already booked.";
    public static final String MSG_CONFIRM_CANCEL_CLASS = "Cancel this class?\nIts bookings will be cancelled "
            + "and paid bookings refunded.";
    public static final String MSG_PROBLEM_LOCKED = "This problem is already being handled, so it can't be changed.";
    public static final String MSG_NOT_YOUR_RECORD = "You can only change your own records.";
    public static final String MSG_ALREADY_INACTIVE = "This account is already inactive.";
    public static final String MSG_CLASS_FULL = "This class is full.";
    public static final String MSG_CLASS_CANCELLED = "This class has been cancelled.";
    public static final String MSG_CLASS_STARTED = "This class has already started.";
    public static final String MSG_ALREADY_BOOKED = "You have already booked this class.";
    public static final String MSG_TIME_CLASH = "You already have a class at this time.";
    public static final String MSG_ROOM_CLASH = "This room is already booked at this time.";
    public static final String MSG_BOOKING_CANCELLED = "This booking is already cancelled.";
    public static final String MSG_SAME_DISCIPLINE = "You can only move to a class of the same discipline.";
    public static final String MSG_SAME_CLASS = "Choose a different class.";
    public static final String MSG_ALREADY_PAID = "This booking is already paid.";
    public static final String MSG_RATE_ATTENDED = "You can rate only classes you attended.";
    public static final String MSG_ALREADY_RATED = "You have already rated this class.";
    public static final String MSG_BOOKED = "Class booked. You can pay for it on the Payments screen.";
    public static final String MSG_PAID = "Payment saved.";
    public static final String MSG_PAY_FAILED =
            "The payment was not completed. Double-click the booking to try again.";
    public static final String MSG_YOU_PAID = "You have already paid %s by %s on %s.";
    public static final String MSG_YOU_WERE_REFUNDED =
            "This booking was cancelled and refunded: %s, paid by %s on %s.";
    public static final String MSG_WAITING_PAYMENT = "Waiting for payment...";
    public static final String MSG_TEST_MODE = "Scan with your phone camera. Test mode: no real money is used.";
    public static final String MSG_NO_INTERNET = "Could not connect. Check your internet connection.";
    public static final String MSG_GATEWAY_REFUSED = "Stripe refused the request: ";
    public static final String MSG_GATEWAY_ANSWER = "Stripe sent an answer the app can't read.";
    public static final String MSG_NOT_ONLINE = "This payment method can't be paid online.";
    public static final String MSG_TEST_KEY_ONLY = "stripe-key.txt must hold a Stripe test key (sk_test_...).";
    public static final String MSG_NO_QR = "No QR code available. Use Open in browser.";
    public static final String MSG_NO_BROWSER = "Could not open the browser.";
    public static final String MSG_CONFIRM_CLOSE_ANYWAY =
            "Close anyway? If you have already paid, tell an administrator.";
    public static final String NONE = "-"; // an empty table cell
    public static final String STATUS_UNPAID = "UNPAID"; // shown for a booking, never saved
    public static final String MSG_RATED = "Thank you. Your rating was saved.";
    public static final String MSG_ATTENDANCE_TOO_EARLY = "Attendance can only be taken once the class has started.";
    public static final String MSG_PROBLEM_STATUS_BACK = "The status can't go back to an earlier step.";
    public static final String MSG_TIME_LOCKED = "The date and time can't change once students have booked. "
            + "Cancel the class and add a new one instead.";
    public static final String MSG_DISCIPLINE_LOCKED = "The discipline can't change once students have booked.";
    public static final String MSG_INSTRUCTOR_HAS_CLASSES = "This instructor still has upcoming classes. "
            + "Cancel them first.";
    public static final String MSG_CONFIRM_DEACTIVATE_STUDENT = MSG_CONFIRM_DEACTIVATE
            + "\nIts upcoming bookings will be cancelled and paid ones refunded.";
    public static final String MSG_DETAILS_SAVED = "Your details were saved.";
    public static final String MSG_PASSWORD_CHANGED = "Your password was changed.";
    public static final String MSG_CONFIRM_LOGOUT = "Log out of SDAMS?";
    public static final String TIP_PASSWORD_IN_PROFILE = "The user changes their own password in My Profile.";
    public static final String MSG_EXPORTED = "Saved to %s";
    public static final String MSG_SAVE_FAILED = "Could not save %s.";
    public static final String MSG_NOTHING_TO_EXPORT = "There are no rows to export.";
    public static final String MSG_EMPTY_TABLE = "Nothing to show yet.";
    public static final String MSG_NO_ROWS = "No %s to show."; // e.g. "No bookings to show."
    public static final String MSG_NO_EMAIL_APP = "No email app is set up on this computer.";
    public static final String MSG_WARNING_BY_STUDENT = "Choose Summarise by: Student to send a warning.";
    public static final String MSG_NOT_LOW_ATTENDANCE =
            "This student's attendance is not below " + LOW_ATTENDANCE_PERCENT + "%, so no warning is needed.";
    public static final String WARNING_SUBJECT = "Attendance warning - Self Defence Academy";
    public static final String WARNING_LETTER = "Dear %s,\n\n"
            + "Your class attendance is %d%%, below the academy's minimum of %d%%.\n"
            + "You attended %d of your %d classes (%d of them late) and missed %d.\n\n"
            + "Please attend your booked classes. If something is stopping you, reply to this email "
            + "and we will help.\n\n"
            + "Attendance Officer\nSelf Defence Academy";
    public static final String MSG_NOTHING_TO_PRINT = "There are no rows to print.";
    public static final String MSG_PRINT_FAILED =
            "The page could not be printed. Check the printer and try again.";
    public static final String MSG_ATTENDANCE_SAVED = "Attendance saved.";
    public static final String MSG_NO_BOOKINGS = "This class has no booked students.";
    public static final String MSG_CONFIRM_CANCEL_BOOKING = "Cancel this booking?\nIf it is paid, "
            + "the payment will be refunded.";
    public static final String MSG_LOGIN_FAILED = "Invalid username or password.";
    public static final String MSG_LOGIN_EMPTY = "Enter your username and password.";
    public static final String MSG_ACCOUNT_LOCKED = "Account locked after 3 failed attempts. "
            + "Restart the app or contact an administrator.";
    public static final String MSG_ACCOUNT_INACTIVE = "This account is inactive. Contact an administrator.";
    public static final String MSG_WRONG_PASSWORD = "Current password is incorrect.";
    public static final String MSG_PASSWORD_MISMATCH = "The new passwords do not match.";
    public static final String MSG_SELECT_ROW = "Please select a row first.";
    public static final String MSG_RECORD_NOT_FOUND = "Record %s was not found.";
    public static final String MSG_START_FAILED = "SDAMS could not start: ";
}
