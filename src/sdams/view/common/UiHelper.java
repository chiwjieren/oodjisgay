package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;

/**
 * Small building blocks every screen uses: labels, cards and message boxes.
 *
 * @author Player H
 */
public final class UiHelper {

    private static final String CLOSE = "close";

    private UiHelper() {
    }

    /** Shows an error message box. */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows an information message box. */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SDAMS", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Asks a yes/no question. Returns true for Yes. */
    public static boolean confirm(Component parent, String message) {
        int answer = JOptionPane.showConfirmDialog(parent, message, "Please confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    /** Big page title. */
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);
        return label;
    }

    /** Grey line under a title. */
    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL_FONT);
        label.setForeground(Theme.MUTED_TEXT);
        return label;
    }

    /** Bold label above a field. */
    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.LABEL_FONT);
        return label;
    }

    /** Red label under a field. A space keeps its height when empty. */
    public static JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(Theme.SMALL_FONT);
        label.setForeground(Theme.DANGER);
        return label;
    }

    /** Puts a message in an error label, wrapped to the label's width so long messages aren't cut off. */
    public static void setErrorText(JLabel label, String message) {
        String safe = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        int width = Math.max(label.getWidth(), Theme.MIN_ERROR_WIDTH);
        label.setPreferredSize(null);
        label.setText("<html>" + safe + "</html>");
        // Keep the current width (so the window can't grow wider) and ask the HTML view how tall the wrapped text is
        View view = (View) label.getClientProperty(BasicHTML.propertyKey);
        view.setSize(width, 0);
        label.setPreferredSize(new Dimension(width, (int) Math.ceil(view.getPreferredSpan(View.Y_AXIS))));
        // A dialog is sized to its contents, so it has to grow to show the extra lines
        Window window = SwingUtilities.getWindowAncestor(label);
        if (window instanceof JDialog) {
            window.pack();
        }
    }

    /** Empties an error label and lets it go back to one line high. */
    public static void clearErrorText(JLabel label) {
        label.setPreferredSize(null);
        label.setText(" ");
    }

    /** Label on top, field in the middle, error underneath. */
    public static JPanel fieldBlock(String labelText, JComponent field, JLabel errorLabel) {
        JPanel block = new JPanel(new BorderLayout(0, Theme.SMALL_GAP));
        block.setOpaque(false);
        block.add(fieldLabel(labelText), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        block.add(errorLabel, BorderLayout.SOUTH);
        return block;
    }

    /** Moves a left FlowLayout bar back by its first gap, so it lines up with the page title. */
    public static void alignLeft(JPanel bar) {
        bar.setBorder(BorderFactory.createEmptyBorder(0, -Theme.GAP, 0, 0));
    }

    /** Gives a screen the standard grey background and outer padding. */
    public static void pagePadding(JComponent page) {
        page.setBackground(Theme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));
    }

    /** White box with a thin border, used for forms and summary cards. */
    public static JPanel card(JPanel content) {
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING)));
        return content;
    }

    /** Form card: heading on top, fields in the middle, button at the bottom. */
    public static JPanel formCard(String heading, JPanel fields, JButton button) {
        fields.setOpaque(false);
        JPanel content = new JPanel(new BorderLayout(0, Theme.GAP));
        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(Theme.HEADING_FONT);
        content.add(headingLabel, BorderLayout.NORTH);
        // NORTH keeps the fields at their natural height when the card is stretched
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(fields, BorderLayout.NORTH);
        content.add(holder, BorderLayout.CENTER);
        content.add(button, BorderLayout.SOUTH);
        return card(content);
    }

    /** Lets the Escape key close a dialog, like its Cancel button. */
    public static void closeOnEscape(JDialog dialog) {
        JRootPane root = dialog.getRootPane();
        KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, CLOSE);
        root.getActionMap().put(CLOSE, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
    }
}
