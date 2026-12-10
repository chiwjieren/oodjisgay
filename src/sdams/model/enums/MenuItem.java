package sdams.model.enums;

/**
 * Every sidebar entry. Each role picks its own list.
 *
 * @author Player H
 */
public enum MenuItem {
    DASHBOARD("Dashboard"),
    ADMINISTRATORS("Administrators"),
    STAFF_REPORT("Staff Report"),
    REVENUE_REPORT("Revenue Report"),
    STAFF("Staff"),
    STUDENTS("Students"),
    PAYMENT_RECORDS("Payment Records"),
    BOOK_CLASSES("Book Classes"),
    MY_BOOKINGS("My Bookings"),
    PAYMENTS("Payments"),
    RATE_INSTRUCTOR("Rate Instructor"),
    MY_ATTENDANCE("My Attendance"),
    MY_CLASSES("My Classes"),
    REPORT_PROBLEMS("Facility Problems"),
    MY_RATINGS("My Ratings"),
    EQUIPMENT_INVENTORY("Equipment Inventory"),
    MANAGE_PROBLEMS("Facility Problems"),
    STOCK_REPORT("Stock Report"),
    TAKE_ATTENDANCE("Take Attendance"),
    ATTENDANCE_RECORDS("Attendance Records"),
    ATTENDANCE_REPORT("Attendance Report"),
    MY_PROFILE("My Profile");

    private final String displayName;

    MenuItem(String displayName) {
        this.displayName = displayName;
    }

    /** Returns the text shown to the user. */
    public String getDisplayName() {
        return displayName;
    }

    /** Combo boxes show the display name. */
    @Override
    public String toString() {
        return displayName;
    }
}
