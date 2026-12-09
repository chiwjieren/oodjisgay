package sdams.view.common;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/**
 * The login picture: a close-up of a black uniform tied with a red belt.
 *
 * @author Player H
 */
public class UniformPanel extends JPanel { // OOP: inheritance

    private static final double BELT_HEIGHT = 0.70; // how far down the panel the belt sits
    private static final int BELT_THICKNESS = 46;
    private static final int COLLAR = 70;

    /** Creates the panel. Text can be placed on top of the picture. */
    public UniformPanel(LayoutManager layout) {
        super(layout);
        setBackground(Theme.INK);
    }

    // OOP: overriding - draw the picture after the normal background
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = BeltArt.smooth(graphics);
        double width = getWidth();
        double height = getHeight();
        double beltY = height * BELT_HEIGHT;
        double middle = width / 2;

        // The right collar first, then the left one crosses over it and runs on below the belt
        BeltArt.fillShape(g, Theme.INK_SOFT, width - COLLAR, 0, width, 0, width, COLLAR,
                middle, beltY, middle - COLLAR, beltY);
        BeltArt.fillShape(g, Theme.INK_LIGHT, 0, 0, COLLAR, 0, middle + COLLAR, beltY, middle, beltY, 0, COLLAR);
        BeltArt.fillShape(g, Theme.INK_SOFT, middle, beltY, middle + COLLAR, beltY,
                middle + 2 * COLLAR, height, middle + COLLAR, height);
        BeltArt.paintBelt(g, 0, width, middle, beltY, BELT_THICKNESS, Theme.RED);
        g.dispose();
    }
}
