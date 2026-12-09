package sdams.view.common;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Draws the tied martial arts belt used in the logo, the login art, the cards and the menu.
 * Sizes are multiples of the belt's thickness, so the same code draws a tiny or a huge belt.
 *
 * @author Player H
 */
public final class BeltArt {

    private BeltArt() {
    }

    /** Returns a copy of the graphics with smooth edges. Dispose it after drawing. */
    public static Graphics2D smooth(Graphics graphics) {
        Graphics2D copy = (Graphics2D) graphics.create(); // a copy, so our settings don't leak to other parts
        copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return copy;
    }

    /** Fills a shape given as x, y, x, y, ... */
    public static void fillShape(Graphics2D g, Color color, double... points) {
        Path2D shape = new Path2D.Double();
        shape.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            shape.lineTo(points[i], points[i + 1]);
        }
        shape.closePath();
        g.setColor(color);
        g.fill(shape);
    }

    /** Draws a belt from left to right with its knot at (knotX, y). */
    public static void paintBelt(Graphics2D g, double left, double right, double knotX, double y,
            double thickness, Color color) {
        g.setColor(color);
        g.fill(new Rectangle2D.Double(left, y - thickness / 2, right - left, thickness));
        paintKnot(g, knotX, y, thickness, color);
    }

    private static void paintKnot(Graphics2D g, double x, double y, double t, Color color) {
        Color shade = color.darker();
        // Two loose ends, then the knot on top of them
        fillShape(g, shade, x - 0.5 * t, y, x + 0.5 * t, y, x - 0.9 * t, y + 3.1 * t, x - 1.9 * t, y + 2.7 * t);
        fillShape(g, color, x - 0.5 * t, y, x + 0.5 * t, y, x + 2.0 * t, y + 2.5 * t, x + 1.1 * t, y + 3.0 * t);
        fillShape(g, shade, x - 1.0 * t, y - 0.65 * t, x + 0.4 * t, y - 0.95 * t, x + 1.1 * t, y - 0.2 * t,
                x + 0.9 * t, y + 0.75 * t, x - 0.4 * t, y + 0.95 * t, x - 1.1 * t, y + 0.2 * t);
        fillShape(g, color, x - 0.85 * t, y - 0.5 * t, x + 0.35 * t, y - 0.75 * t, x + 0.9 * t, y - 0.15 * t,
                x + 0.75 * t, y + 0.3 * t, x - 0.9 * t, y + 0.15 * t);
    }
}
