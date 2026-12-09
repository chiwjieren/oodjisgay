package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import sdams.exception.SdamsException;
import sdams.service.AppServices;
import sdams.util.Constants;

/**
 * The sign-in window shown when the app starts.
 *
 * @author Player H
 */
public class LoginFrame extends JFrame {

    private static final int LOGO_SIZE = 120;
    private static final int BRAND_PADDING = 48;

    private final AppServices services;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JCheckBox showPasswordBox = new JCheckBox("Show password");
    private final JLabel errorLabel = UiHelper.errorLabel();
    private final char hiddenEchoChar = passwordField.getEchoChar();

    /** Builds the window. */
    public LoginFrame(AppServices services) {
        super("SDAMS - Sign in");
        this.services = services;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Logo.windowIcon());
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    private JPanel buildBrandPanel() {
        JPanel text = new JPanel(new GridLayout(0, 1));
        text.setOpaque(false);
        text.add(brandLabel("Self Defence", Theme.HERO_FONT, Theme.SURFACE));
        text.add(brandLabel("Academy", Theme.HERO_FONT, Theme.SURFACE));
        text.add(brandLabel("Management System", Theme.TITLE_FONT, Theme.SURFACE));
        text.add(brandLabel("Karate · Judo · Taekwondo · MMA", Theme.HEADING_FONT, Theme.MUTED_ON_INK));
        JPanel top = new JPanel(new BorderLayout(0, Theme.PADDING));
        top.setOpaque(false);
        top.add(new JLabel(new Logo(LOGO_SIZE), SwingConstants.LEFT), BorderLayout.NORTH);
        top.add(text, BorderLayout.CENTER);
        JPanel panel = new UniformPanel(new BorderLayout()); // OOP: upcasting
        panel.setBorder(BorderFactory.createEmptyBorder(BRAND_PADDING, BRAND_PADDING, BRAND_PADDING, BRAND_PADDING));
        panel.add(top, BorderLayout.NORTH);
        return panel;
    }

    private JLabel brandLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JPanel buildFormPanel() {
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, Theme.SMALL_GAP));
        fields.setOpaque(false);
        fields.add(UiHelper.title("Sign in"));
        fields.add(UiHelper.fieldLabel(Constants.FIELD_USERNAME));
        fields.add(usernameField);
        fields.add(UiHelper.fieldLabel(Constants.FIELD_PASSWORD));
        fields.add(passwordField);
        showPasswordBox.setOpaque(false);
        fields.add(showPasswordBox);
        JButton loginButton = Theme.primaryButton("Login");
        // The error sits outside the grid, so a long message can wrap onto more lines
        JPanel bottom = new JPanel(new BorderLayout(0, Theme.SMALL_GAP));
        bottom.setOpaque(false);
        bottom.add(errorLabel, BorderLayout.NORTH);
        bottom.add(loginButton, BorderLayout.SOUTH);
        JPanel form = new JPanel(new BorderLayout(0, Theme.SMALL_GAP));
        form.add(fields, BorderLayout.CENTER);
        form.add(bottom, BorderLayout.SOUTH);

        showPasswordBox.addActionListener(e -> togglePassword());
        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton); // Enter key logs in

        // GridBagLayout with one child keeps the card centred
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BACKGROUND);
        outer.add(UiHelper.card(form));
        return outer;
    }

    private void togglePassword() {
        if (showPasswordBox.isSelected()) {
            passwordField.setEchoChar((char) 0);
        } else {
            passwordField.setEchoChar(hiddenEchoChar);
        }
    }

    private void login() {
        try {
            String password = new String(passwordField.getPassword());
            services.getAuthService().login(usernameField.getText(), password); // starts the Session
            new MainFrame(services).setVisible(true);
            dispose();
        } catch (SdamsException e) {
            UiHelper.setErrorText(errorLabel, e.getMessage());
        }
    }
}
