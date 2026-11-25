package sdams.view.common;

import java.awt.BorderLayout;
import javax.swing.JPanel;

/**
 * Temporary screen for menu items that are not built yet. Removed in Phase 4.
 *
 * @author Player H
 */
public class PlaceholderPanel extends JPanel {

    /** Shows the screen name and a short note. */
    public PlaceholderPanel(String screenName) {
        super(new BorderLayout());
        UiHelper.pagePadding(this);
        add(UiHelper.heading(screenName, "This screen is coming soon."), BorderLayout.NORTH);
    }
}
