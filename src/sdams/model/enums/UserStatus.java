package sdams.model.enums;

/**
 * Whether a user can log in.
 *
 * @author Player H
 */
public enum UserStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String displayName;

    UserStatus(String displayName) {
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
