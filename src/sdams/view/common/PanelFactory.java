package sdams.view.common;

import javax.swing.JPanel;
import sdams.model.User;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;

/**
 * Creates the screen for each sidebar item.
 *
 * @author Player H
 */
public class PanelFactory {

    private final AppServices services;
    private final User user;

    /** Remembers the services and the logged-in user for the screens. */
    public PanelFactory(AppServices services, User user) {
        this.services = services;
        this.user = user;
    }

    /** Returns the screen for a menu item. */
    public JPanel createPanel(MenuItem item) {
        switch (item) {
            case MY_PROFILE:
                return new ProfilePanel(services, user);
            default:
                // Screens not built yet (Phase 3)
                return new PlaceholderPanel(item.getDisplayName());
        }
    }
}
