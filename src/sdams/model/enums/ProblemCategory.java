package sdams.model.enums;

/**
 * Types of facility problem.
 *
 * @author Player H
 */
public enum ProblemCategory {
    DAMAGED_MATS("Damaged mats"),
    LIGHTING("Lighting"),
    AIR_CONDITIONING("Air-conditioning"),
    PLUMBING("Plumbing"),
    EQUIPMENT("Equipment"),
    OTHER("Other");

    private final String displayName;

    ProblemCategory(String displayName) {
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
