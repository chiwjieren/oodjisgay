package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import sdams.model.User;

/**
 * Top bar: app name, logged-in user and the Logout button.
 *
 * @author Player H
 */
public class HeaderBar extends JPanel {

    private static final int LOGO_SIZE = 44;

    private final JLabel userLabel = new JLabel();

    /** Builds the bar. onLogout runs when Logout is clicked. */
    public HeaderBar(User user, ActionListener onLogout) {
        super(new BorderLayout());
        setBackground(Theme.INK);
        setBorder(BorderFactory.createEmptyBorder(Theme.GAP, Theme.PADDING, Theme.GAP, Theme.PADDING));

        JLabel appName = new JLabel("SDAMS", new Logo(LOGO_SIZE), SwingConstants.LEFT);
        appName.setFont(Theme.TITLE_FONT);
        appName.setForeground(Theme.SURFACE);
        appName.setIconTextGap(Theme.GAP);
        add(appName, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, Theme.SMALL_GAP));
        right.setOpaque(false);
        JButton logoutButton = Theme.darkButton("Logout");
        logoutButton.addActionListener(onLogout);
        userLabel.setForeground(Theme.MUTED_ON_INK);
        right.add(userLabel);
        right.add(logoutButton);
        add(right, BorderLayout.EAST);
        setUser(user);
    }

    /** Shows "name · role". */
    public void setUser(User user) {
        userLabel.setText(user.getFullName() + " · " + user.getRole().getDisplayName());
    }
}
