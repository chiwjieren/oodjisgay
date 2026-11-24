package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sdams.model.User;

/**
 * Top bar: app name, logged-in user and the Logout button.
 *
 * @author Player H
 */
public class HeaderBar extends JPanel {

    private final JLabel userLabel = new JLabel();

    /** Builds the bar. onLogout runs when Logout is clicked. */
    public HeaderBar(User user, ActionListener onLogout) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.BUTTON_PAD_Y, Theme.BUTTON_PAD_X, Theme.BUTTON_PAD_Y, Theme.BUTTON_PAD_X)));

        JLabel appName = new JLabel("SDAMS");
        appName.setFont(Theme.HEADING_FONT);
        add(appName, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        right.setOpaque(false);
        JButton logoutButton = Theme.plainButton("Logout");
        logoutButton.addActionListener(onLogout);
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
