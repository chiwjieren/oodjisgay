package sdams.model.enums;

/**
 * Allowed ways to pay.
 *
 * @author Player H
 */
public enum PaymentMethod {
    CASH("Cash"),
    CARD("Card"),
    ONLINE_BANKING("Online banking"),
    E_WALLET("E-wallet");

    private final String displayName;

    PaymentMethod(String displayName) {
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
