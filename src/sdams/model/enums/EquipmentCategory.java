package sdams.model.enums;

/**
 * Types of training equipment.
 *
 * @author Player H
 */
public enum EquipmentCategory {
    MATS("Mats"),
    PUNCHING_BAGS("Punching bags"),
    GLOVES("Gloves"),
    UNIFORMS("Uniforms"),
    PROTECTIVE_GEAR("Protective gear"),
    OTHER("Other");

    private final String displayName;

    EquipmentCategory(String displayName) {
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
