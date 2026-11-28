package sdams.model.enums;

/**
 * Training rooms where classes are held.
 *
 * @author Player J
 */
public enum Room {
    DOJO_1("Dojo 1"),
    DOJO_2("Dojo 2"),
    DOJO_3("Dojo 3"),
    MAIN_HALL("Main Hall");

    private final String displayName;

    Room(String displayName) {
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
