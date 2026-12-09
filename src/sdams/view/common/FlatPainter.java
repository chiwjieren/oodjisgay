package sdams.view.common;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.Painter;

/**
 * Replaces Nimbus's shiny boxes with a flat one: one fill colour and one thin border.
 *
 * @author Player H
 */
public class FlatPainter implements Painter<JComponent> { // OOP: interface - Nimbus calls paint()

    private final Color fill;
    private final Color border;
    private final int corner;

    /** Creates a painter. A null fill draws only the border. */
    public FlatPainter(Color fill, Color border, int corner) {
        this.fill = fill;
        this.border = border;
        this.corner = corner;
    }

    @Override
    public void paint(Graphics2D graphics, JComponent component, int width, int height) {
        Graphics2D g = BeltArt.smooth(graphics);
        if (fill != null) {
            g.setColor(fill);
            g.fillRoundRect(0, 0, width - 1, height - 1, corner, corner);
        }
        g.setColor(border);
        g.drawRoundRect(0, 0, width - 1, height - 1, corner, corner);
        g.dispose();
    }
}
