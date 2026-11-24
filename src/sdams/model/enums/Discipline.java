package sdams.model.enums;

/**
 * Martial arts taught at the academy.
 *
 * @author Player H
 */
public enum Discipline {
    KARATE("Karate"),
    JUDO("Judo"),
    TAEKWONDO("Taekwondo"),
    MMA("MMA"),
    OTHER("Other");

    private final String displayName;

    Discipline(String displayName) {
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
