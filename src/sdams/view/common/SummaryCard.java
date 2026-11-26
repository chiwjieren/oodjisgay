package sdams.view.common;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A small white card with a label and one big value, e.g. "Total ratings 12".
 *
 * @author Player H
 */
public class SummaryCard extends JPanel { // OOP: inheritance - a card is a JPanel

    private final JLabel valueLabel = new JLabel("-");

    /** Creates the card with its label. The value is set later. */
    public SummaryCard(String label) {
        super(new GridLayout(2, 1));
        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(Theme.TEXT);
        add(UiHelper.subtitle(label));
        add(valueLabel);
        UiHelper.card(this);
    }

    /** Returns the font of the big value, e.g. to check it can draw a symbol. */
    public Font getValueFont() {
        return valueLabel.getFont();
    }

    /** Shows a new value. */
    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
