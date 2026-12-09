package sdams.view.common;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;

/**
 * A small coloured dot shown next to a status.
 *
 * @author Player H
 */
public class DotIcon implements Icon { // OOP: interface

    private static final int SIZE = 10;

    private final Color color;

    /** Creates a dot in one colour. */
    public DotIcon(Color color) {
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = BeltArt.smooth(graphics);
        g.setColor(color);
        g.fillOval(x, y, SIZE, SIZE);
        g.dispose();
    }
}
