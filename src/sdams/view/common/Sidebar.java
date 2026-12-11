package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import sdams.model.enums.MenuItem;

/**
 * Left menu with only the current role's items, plus My Profile at the bottom.
 *
 * @author Player H
 */
public class Sidebar extends JPanel {

    private final Map<MenuItem, ThemeButton> buttons = new EnumMap<>(MenuItem.class);
    private final MainFrame mainFrame;

    /** Builds one button per menu item. */
    public Sidebar(List<MenuItem> items, MainFrame mainFrame) {
        super(new BorderLayout());
        this.mainFrame = mainFrame;
        setBackground(Theme.INK);
        setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        setBorder(BorderFactory.createEmptyBorder(Theme.GAP, Theme.GAP, Theme.PADDING, Theme.GAP));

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
        for (Map.Entry<MenuItem, ThemeButton> entry : buttons.entrySet()) {
            ThemeButton button = entry.getValue();
            if (entry.getKey() == selected) {
                button.setBackground(Theme.RED);
                button.setHoverColor(Theme.RED); // stays red under the mouse
                button.setForeground(Theme.SURFACE);
                button.setIcon(new BeltIcon(Theme.SURFACE)); // the current page wears the belt
            } else {
                button.setBackground(Theme.INK);
                button.setHoverColor(Theme.INK_LIGHT);
                button.setForeground(Theme.MUTED_ON_INK);
                button.setIcon(null);
            }
        }
    }

    private ThemeButton makeButton(MenuItem item) {
        ThemeButton button = Theme.darkButton(item.getDisplayName());
        button.setIconTextGap(Theme.CELL_PADDING);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(Theme.GAP, Theme.GAP, Theme.GAP, Theme.GAP));
        button.addActionListener(e -> mainFrame.showScreen(item));
        buttons.put(item, button);
        return button;
    }
}
