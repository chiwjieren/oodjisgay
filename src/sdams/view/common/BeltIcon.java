package sdams.view.common;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;

/**
 * A tiny tied belt, shown next to the current menu item.
 *
 * @author Player H
 */
public class BeltIcon implements Icon { // OOP: interface

    private static final int WIDTH = 22;
    private static final int HEIGHT = 16;
    private static final int THICKNESS = 4;
    private static final int BELT_Y = 5;

    private final Color color;

    /** Creates a belt in one colour. */
    public BeltIcon(Color color) {
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return WIDTH;
    }

    @Override
    public int getIconHeight() {
        return HEIGHT;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = BeltArt.smooth(graphics);
        g.translate(x, y);
        BeltArt.paintBelt(g, 0, WIDTH, WIDTH / 2.0, BELT_Y, THICKNESS, color);
        g.dispose();
    }
}
