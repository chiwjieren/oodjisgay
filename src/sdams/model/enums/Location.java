package sdams.model.enums;

/**
 * Places in the academy where a facility problem can be reported.
 *
 * @author Player J
 */
public enum Location {
    DOJO_1("Dojo 1"),
    DOJO_2("Dojo 2"),
    DOJO_3("Dojo 3"),
    MAIN_HALL("Main Hall"),
    CHANGING_ROOM("Changing Room"),
    RECEPTION("Reception"),
    STORE_ROOM("Store Room"),
    OTHER("Other");

    private final String displayName;

    Location(String displayName) {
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
