package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Small building blocks every screen uses: labels, cards and message boxes.
 *
 * @author Player H
 */
public final class UiHelper {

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

    /** Label on top, field in the middle, error underneath. */
    public static JPanel fieldBlock(String labelText, JComponent field, JLabel errorLabel) {
        JPanel block = new JPanel(new BorderLayout(0, Theme.SMALL_GAP));
        block.setOpaque(false);
        block.add(fieldLabel(labelText), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        block.add(errorLabel, BorderLayout.SOUTH);
        return block;
    }

    /** Page title with a grey subtitle underneath. */
    public static JPanel heading(String titleText, String subtitleText) {
        JPanel heading = new JPanel(new GridLayout(2, 1));
        heading.setOpaque(false);
        heading.add(title(titleText));
        heading.add(subtitle(subtitleText));
        return heading;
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
        content.add(fields, BorderLayout.CENTER);
        content.add(button, BorderLayout.SOUTH);
        return card(content);
    }
}
