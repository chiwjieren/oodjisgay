package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;
import sdams.model.User;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.Session;

/**
 * The window after login: header on top, sidebar on the left, screens on the right.
 *
 * @author Player H
 */
public class MainFrame extends JFrame {

    private final AppServices services;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<MenuItem, JPanel> screens = new EnumMap<>(MenuItem.class);
    // OOP: composition - the frame is built from a header, a sidebar and a content area
    private final HeaderBar headerBar;
    private final Sidebar sidebar;

    /** Builds one screen (card) for every menu item of the logged-in user's role. */
    public MainFrame(AppServices services) {
        super("SDAMS - " + Session.getCurrentUser().getRole().getDisplayName());
        this.services = services;
        User user = Session.getCurrentUser(); // OOP: static - the one logged-in user, set by AuthService
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Logo.windowIcon());
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);

        // OOP: polymorphism - getMenuItems() gives a different list for each role
        List<MenuItem> items = new ArrayList<>(user.getMenuItems());
        items.add(MenuItem.MY_PROFILE);
        PanelFactory panelFactory = new PanelFactory(services, user);
        for (MenuItem item : items) {
            JPanel screen = panelFactory.createPanel(item);
            screens.put(item, screen);
            contentPanel.add(screen, item.name());
        }

        headerBar = new HeaderBar(user, e -> logout());
        sidebar = new Sidebar(user.getMenuItems(), this);
        setLayout(new BorderLayout());
        add(headerBar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        showScreen(MenuItem.DASHBOARD);
    }

    /** Shows a screen and reloads its data. */
    public void showScreen(MenuItem item) {
        JPanel screen = screens.get(item);
        // OOP: instanceof + downcast - only some screens can refresh
        if (screen instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
        cardLayout.show(contentPanel, item.name());
        sidebar.setSelected(item);
    }

    /** Updates the name in the header after the profile changes. */
    public void updateHeader(User user) {
        headerBar.setUser(user);
    }

    private void logout() {
        if (UiHelper.confirm(this, Constants.MSG_CONFIRM_LOGOUT)) {
            services.getAuthService().logout();
            new LoginFrame(services).setVisible(true);
            dispose();
        }
    }
}
