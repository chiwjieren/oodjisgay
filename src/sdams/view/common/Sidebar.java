package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import sdams.model.enums.MenuItem;

/**
 * Left menu with only the current role's items, plus My Profile at the bottom.
 *
 * @author Player H
 */
public class Sidebar extends JPanel {

    private final Map<MenuItem, JButton> buttons = new EnumMap<>(MenuItem.class);
    private final MainFrame mainFrame;

    /** Builds one button per menu item. */
    public Sidebar(List<MenuItem> items, MainFrame mainFrame) {
        super(new BorderLayout());
        this.mainFrame = mainFrame;
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.GAP, Theme.GAP, Theme.GAP, Theme.GAP)));

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, Theme.SMALL_GAP));
        menu.setOpaque(false);
        for (MenuItem item : items) {
            menu.add(makeButton(item));
        }
        add(menu, BorderLayout.NORTH);
        add(makeButton(MenuItem.MY_PROFILE), BorderLayout.SOUTH);
    }

    /** Highlights the selected item. */
    public void setSelected(MenuItem selected) {
        for (Map.Entry<MenuItem, JButton> entry : buttons.entrySet()) {
            JButton button = entry.getValue();
            if (entry.getKey() == selected) {
                button.setBackground(Theme.PRIMARY);
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(Theme.SURFACE);
                button.setForeground(Theme.TEXT);
            }
        }
    }

    private JButton makeButton(MenuItem item) {
        JButton button = new JButton(item.getDisplayName());
        button.setFont(Theme.BODY_FONT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(Theme.GAP, Theme.GAP, Theme.GAP, Theme.GAP));
        button.addActionListener(e -> mainFrame.showScreen(item));
        buttons.put(item, button);
        return button;
    }
}
