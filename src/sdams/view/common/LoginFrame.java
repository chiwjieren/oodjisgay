package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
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
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    private JPanel buildBrandPanel() {
        JPanel text = new JPanel(new GridLayout(3, 1, 0, Theme.GAP));
        text.setOpaque(false);
        JLabel name = new JLabel("Self Defence Academy", SwingConstants.CENTER);
        name.setFont(Theme.TITLE_FONT);
        JLabel system = new JLabel("Management System", SwingConstants.CENTER);
        system.setFont(Theme.HEADING_FONT);
        JLabel styles = new JLabel("Karate · Judo · Taekwondo · MMA", SwingConstants.CENTER);
        styles.setForeground(Theme.MUTED_TEXT);
        text.add(name);
        text.add(system);
        text.add(styles);
        JPanel panel = new JPanel(new GridBagLayout()); // centres the text
        panel.setBackground(Theme.BRAND_BACKGROUND);
        panel.add(text);
        return panel;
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
