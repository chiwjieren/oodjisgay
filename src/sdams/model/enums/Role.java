package sdams.model.enums;

/**
 * The six user roles. The constant name is the code saved in users.txt.
 *
 * @author Player H
 */
// OOP: enum with a field and methods
public enum Role {
    MANAGER("Manager"),
    ADMIN("Administrator"),
    INSTRUCTOR("Instructor"),
    STUDENT("Student"),
    FACILITIES("Facilities Officer"),
    ATTENDANCE("Attendance Officer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    /** Returns the text shown to the user. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns true for the staff an administrator manages. */
    public boolean isStaff() {
        return this == INSTRUCTOR || this == FACILITIES || this == ATTENDANCE;
    }

    /** Returns the staff roles, in menu order. */
    public static Role[] getStaffRoles() {
        return new Role[] {INSTRUCTOR, FACILITIES, ATTENDANCE};
    }

    /** Combo boxes show the display name. */
    @Override
    public String toString() {
        return displayName;
    }
}
