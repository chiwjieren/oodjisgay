package sdams.view.common;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A white card with a red belt, a label and one big value, e.g. "Total ratings 12".
 *
 * @author Player H
 */
public class SummaryCard extends JPanel { // OOP: inheritance - a card is a JPanel

    private static final int BELT_THICKNESS = 7;
    private static final int BELT_Y = 12;
    private static final int KNOT_FROM_RIGHT = 44;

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

    // OOP: overriding - ties a red belt across the top of the card
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = BeltArt.smooth(graphics);
        BeltArt.paintBelt(g, 0, getWidth(), getWidth() - KNOT_FROM_RIGHT, BELT_Y, BELT_THICKNESS, Theme.RED);
        g.dispose();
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
