package sdams.view.common;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * One colour palette, one font and the button styles for the whole app.
 *
 * @author Player H
 */
public final class Theme {

    public static final Color PRIMARY = new Color(15, 118, 110);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color BACKGROUND = new Color(243, 244, 246);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(209, 213, 219);
    public static final Color TEXT = new Color(17, 24, 39);
    public static final Color MUTED_TEXT = new Color(107, 114, 128);
    public static final Color BRAND_BACKGROUND = new Color(229, 231, 235);

    private static final String FONT_NAME = Font.SANS_SERIF;
    public static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, 22);
    public static final Font HEADING_FONT = new Font(FONT_NAME, Font.BOLD, 15);
    public static final Font BODY_FONT = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font LABEL_FONT = new Font(FONT_NAME, Font.BOLD, 12);
    public static final Font SMALL_FONT = new Font(FONT_NAME, Font.PLAIN, 12);

    public static final int SMALL_GAP = 4;
    public static final int GAP = 12;
    public static final int PADDING = 24;
    public static final int WINDOW_WIDTH = 1100;
    public static final int WINDOW_HEIGHT = 700;
    public static final int SIDEBAR_WIDTH = 190;
    public static final int TABLE_ROW_HEIGHT = 28;
    public static final int SEARCH_COLUMNS = 18;
    public static final int BUTTON_PAD_Y = 8;
    public static final int BUTTON_PAD_X = 16;
    public static final int DIALOG_MIN_WIDTH = 520;
    public static final int MIN_ERROR_WIDTH = 160; // error text wraps at least this wide
    public static final int CHOOSER_WIDTH = 300; // drop-downs whose list can be empty

    private Theme() {
    }

    /** Switches to the built-in Nimbus look and feel. */
    public static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | UnsupportedLookAndFeelException e) {
            System.err.println("Nimbus is not available, using the default look and feel.");
        }
        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusSelectionBackground", PRIMARY);
        UIManager.put("defaultFont", BODY_FONT);
    }

    /** Green button for the main action (Save, Add, Login). */
    public static JButton primaryButton(String text) {
        return makeButton(text, PRIMARY, Color.WHITE, PRIMARY);
    }

    /** White button with red text for Delete and Cancel booking. */
    public static JButton dangerButton(String text) {
        return makeButton(text, SURFACE, DANGER, DANGER);
    }

    /** White button for everything else. */
    public static JButton plainButton(String text) {
        return makeButton(text, SURFACE, TEXT, BORDER);
    }

    private static JButton makeButton(String text, Color background, Color foreground, Color border) {
        JButton button = new JButton(text);
        button.setFont(LABEL_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        // Nimbus ignores the background colour unless we paint it ourselves
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(BUTTON_PAD_Y, BUTTON_PAD_X, BUTTON_PAD_Y, BUTTON_PAD_X)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
