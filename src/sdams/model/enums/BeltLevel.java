package sdams.model.enums;

/**
 * A student's belt level.
 *
 * @author Player H
 */
public enum BeltLevel {
    WHITE("White"),
    YELLOW("Yellow"),
    ORANGE("Orange"),
    GREEN("Green"),
    BLUE("Blue"),
    BROWN("Brown"),
    BLACK("Black");

    private final String displayName;

    BeltLevel(String displayName) {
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
