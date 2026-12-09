package sdams.view.common;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

/**
 * The academy logo: a white uniform with a black belt on a red circle.
 * It is drawn with code, so it stays sharp at any size and needs no image file.
 *
 * @author Player H
 */
public class Logo implements Icon { // OOP: interface - any JLabel can show an Icon

    private static final double DESIGN_SIZE = 100; // the shapes below are planned on a 100 x 100 grid
    private static final double RING = 6;
    private static final int WINDOW_ICON_SIZE = 64;

    private final int size;

    /** Creates a square logo. size is its width and height. */
    public Logo(int size) {
        this.size = size;
    }

    /** Returns the logo as an image for the window's title bar. */
    public static Image windowIcon() {
        Logo logo = new Logo(WINDOW_ICON_SIZE);
        BufferedImage image = new BufferedImage(logo.size, logo.size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        logo.paintIcon(null, g, 0, 0);
        g.dispose();
        return image;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    // OOP: overriding - Swing calls this when it draws the label
    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = BeltArt.smooth(graphics);
        g.translate(x, y);
        g.scale(size / DESIGN_SIZE, size / DESIGN_SIZE);
        g.setColor(Theme.RED);
        g.fill(new Ellipse2D.Double(0, 0, DESIGN_SIZE, DESIGN_SIZE));
        paintUniform(g);
        g.dispose();
    }

    private void paintUniform(Graphics2D g) {
        // Shoulders with a V neck, cut to a smaller circle so a red ring stays around them
        Area body = new Area(new Polygon(new int[] {0, 0, 32, 50, 68, 100, 100},
                new int[] {100, 38, 18, 52, 18, 38, 100}, 7));
        body.intersect(new Area(new Ellipse2D.Double(RING, RING, DESIGN_SIZE - 2 * RING, DESIGN_SIZE - 2 * RING)));
        g.setColor(Theme.SURFACE);
        g.fill(body);
        // The two collar bands, left over right, then the belt
        BeltArt.fillShape(g, Theme.INK, 68, 18, 74, 21, 53, 60, 46, 59);
        BeltArt.fillShape(g, Theme.INK, 32, 18, 26, 21, 49, 66, 58, 66);
        BeltArt.paintBelt(g, 12, 88, 50, 68, 8, Theme.INK);
    }
}
