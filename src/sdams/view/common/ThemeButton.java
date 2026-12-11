package sdams.view.common;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * A flat button with rounded corners that changes colour under the mouse.
 *
 * @author Player H
 */
public class ThemeButton extends JButton { // OOP: inheritance - a JButton that only looks different

    private final Color border;
    private Color hover;

    /** Creates the button with its normal, text, border and mouse-over colours. */
    public ThemeButton(String text, Color background, Color foreground, Color border, Color hover) {
        super(text);
        this.border = border;
        this.hover = hover;
        setFont(Theme.LABEL_FONT);
        setBackground(background);
        setForeground(foreground);
        // We draw the button ourselves, so turn off Nimbus's own drawing
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(Theme.BUTTON_PAD_Y, Theme.BUTTON_PAD_X,
                Theme.BUTTON_PAD_Y, Theme.BUTTON_PAD_X));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Changes the mouse-over colour, e.g. for the selected sidebar item. */
    public void setHoverColor(Color hover) {
        this.hover = hover;
    }

    // OOP: overriding - draw our background, then let JButton draw the text
    @Override
    protected void paintComponent(Graphics graphics) {
        Color fill = getBackground();
        if (getModel().isPressed()) {
            fill = hover.darker(); // a darker shade while the mouse button is held down
        } else if (getModel().isRollover()) {
            fill = hover;
        }
        Color line = border;
        if (isFocusOwner()) {
            line = Theme.RED; // shows keyboard users where they are
        }
        Graphics2D g = BeltArt.smooth(graphics);
        g.setColor(fill);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.CORNER, Theme.CORNER);
        g.setColor(line);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.CORNER, Theme.CORNER);
        g.dispose();
        super.paintComponent(graphics);
    }
}
