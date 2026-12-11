package sdams.view.common;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.text.StyleContext;

/**
 * One colour palette, one font and the button styles for the whole app.
 *
 * @author Player H
 */
public final class Theme {

    // Black uniform, white uniform and a red belt
    public static final Color INK = new Color(20, 19, 22);
    public static final Color INK_SOFT = new Color(33, 31, 36);
    public static final Color INK_LIGHT = new Color(45, 43, 49);
    public static final Color RED = new Color(200, 28, 38);
    public static final Color DANGER = new Color(176, 20, 30);
    public static final Color DANGER_LIGHT = new Color(253, 236, 236);
    public static final Color BACKGROUND = new Color(240, 240, 242);
    public static final Color SURFACE = Color.WHITE;
    public static final Color STRIPE = new Color(248, 248, 249);
    public static final Color HOVER_ROW = new Color(200, 28, 38, 22); // a see-through red wash under the mouse
    public static final Color BORDER = new Color(208, 207, 212);
    public static final Color TEXT = INK;
    public static final Color MUTED_TEXT = new Color(98, 96, 104);
    public static final Color MUTED_ON_INK = new Color(184, 182, 190);

    // Dots next to statuses
    public static final Color STATUS_ORANGE = new Color(236, 126, 24);
    public static final Color STATUS_GREEN = new Color(34, 139, 78);
    public static final Color STATUS_GREY = new Color(140, 138, 146);

    public static final Font HERO_FONT = font("Segoe UI Black", Font.PLAIN, 42);
    public static final Font TITLE_FONT = font("Segoe UI Black", Font.PLAIN, 26);
    public static final Font HEADING_FONT = font("Segoe UI", Font.BOLD, 16);
    public static final Font BODY_FONT = font("Segoe UI", Font.PLAIN, 13);
    public static final Font LABEL_FONT = font("Segoe UI", Font.BOLD, 12);
    public static final Font SMALL_FONT = font("Segoe UI", Font.PLAIN, 12);

    public static final int SMALL_GAP = 4;
    public static final int GAP = 12;
    public static final int PADDING = 24;
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 720;
    public static final int SIDEBAR_WIDTH = 220;
    public static final int TABLE_ROW_HEIGHT = 36;
    public static final int CELL_PADDING = 8;
    public static final int CORNER = 8;
    public static final int FOCUS_LINE = 2; // a selected field gets a thicker border
    public static final int SEARCH_COLUMNS = 18;
    public static final int SIDE_PANEL_WIDTH = 280;
    public static final int FIELD_HEIGHT = 36;
    public static final int BUTTON_PAD_Y = 8;
    public static final int BUTTON_PAD_X = 16;
    public static final int DIALOG_MIN_WIDTH = 520;
    public static final int MIN_ERROR_WIDTH = 160; // error text wraps at least this wide
    public static final int CHOOSER_WIDTH = 300; // drop-downs whose list can be empty

    private static final Insets FIELD_MARGINS = new Insets(8, 10, 8, 10);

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
        UIManager.put("text", TEXT);
        UIManager.put("nimbusBase", MUTED_TEXT);
        UIManager.put("nimbusBlueGrey", BACKGROUND);
        UIManager.put("nimbusFocus", RED);
        UIManager.put("nimbusSelectionBackground", INK_LIGHT);
        UIManager.getLookAndFeelDefaults().put("defaultFont", BODY_FONT);
        UIManager.put("Table.alternateRowColor", STRIPE);
        flattenNimbus();
    }

    // Swaps Nimbus's shiny boxes for flat ones
    private static void flattenNimbus() {
        for (String field : new String[] {"TextField", "PasswordField"}) {
            UIManager.getLookAndFeelDefaults().put(field + ".contentMargins", FIELD_MARGINS);
            setPainters(field + "[", "borderPainter", null, BORDER, CORNER);
        }
        for (String state : new String[] {"Enabled", "MouseOver", "Focused", "Focused+MouseOver"}) {
            setPainters("CheckBox[" + state + "]", "iconPainter", SURFACE, STATUS_GREY, SMALL_GAP);
        }
        setPainters("ComboBox[", "backgroundPainter", SURFACE, BORDER, CORNER);
        setPainters("Spinner:", "backgroundPainter", SURFACE, BORDER, 0);
        setPainters("Button[", "backgroundPainter", SURFACE, BORDER, CORNER);
        UIManager.getLookAndFeelDefaults().put("ScrollPane.contentMargins", new Insets(1, 1, 1, 1));
        UIManager.getLookAndFeelDefaults().put("TableHeader:\"TableHeader.renderer\".contentMargins",
                new Insets(CELL_PADDING, CELL_PADDING, CELL_PADDING, CELL_PADDING));
        setPainters("ScrollPane[", "borderPainter", null, BORDER, 0);
        setPainters("ScrollBar:ScrollBarThumb", "backgroundPainter", STATUS_GREY, BACKGROUND, CORNER);
        setPainters("ScrollBar:ScrollBarTrack", "backgroundPainter", BACKGROUND, BACKGROUND, 0);
        setPainters("TableHeader:", "backgroundPainter", INK, INK, 0);
    }

    // Nimbus has one painter per state (Enabled, MouseOver, Focused...), so replace every matching one
    private static void setPainters(String prefix, String suffix, Color fill, Color border, int corner) {
        UIDefaults defaults = UIManager.getLookAndFeelDefaults();
        for (Object key : new ArrayList<>(defaults.keySet())) {
            String name = key.toString();
            if (name.startsWith(prefix) && name.endsWith(suffix)) {
                FlatPainter painter = new FlatPainter(fill, border, corner);
                if (name.contains("Focused")) {
                    painter = new FlatPainter(fill, INK, corner, FOCUS_LINE); // black, or it would look like an error
                }
                defaults.put(key, painter);
            }
        }
    }

    // StyleContext adds backup fonts for symbols like the rating stars; new Font() doesn't
    private static Font font(String name, int style, int size) {
        Font font = StyleContext.getDefaultStyleContext().getFont(name, style, size);
        return font.deriveFont((float) size); // a plain copy, or Nimbus would swap it for its own font
    }

    /** Black button for the main action (Save, Add, Login). It turns red under the mouse. */
    public static JButton primaryButton(String text) {
        return new ThemeButton(text, INK, SURFACE, INK, RED);
    }

    /** White button with red text for Delete and Cancel booking. */
    public static JButton dangerButton(String text) {
        return new ThemeButton(text, SURFACE, DANGER, DANGER, DANGER_LIGHT);
    }

    /** White button for everything else. */
    public static JButton plainButton(String text) {
        return new ThemeButton(text, SURFACE, TEXT, BORDER, BACKGROUND);
    }

    /** Button on a black background: the sidebar and Logout. */
    public static ThemeButton darkButton(String text) {
        return new ThemeButton(text, INK, SURFACE, INK, INK_LIGHT);
    }
}
