package sdams.model.enums;

/**
 * Physical condition of an equipment item.
 *
 * @author Player H
 */
public enum EquipmentCondition {
    NEW("New"),
    GOOD("Good"),
    WORN("Worn"),
    DAMAGED("Damaged");

    private final String displayName;

    EquipmentCondition(String displayName) {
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
