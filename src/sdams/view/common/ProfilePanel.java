package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.User;
import sdams.service.AppServices;
import sdams.util.Constants;

/**
 * My Profile: edit contact details and change password. Every role has it.
 *
 * @author Player H
 */
public class ProfilePanel extends JPanel implements Refreshable { // EXTRA: My Profile + change password

    private final AppServices services;
    private final String userId;
    private final JTextField fullNameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField currentPasswordField = new JPasswordField();
    private final JPasswordField newPasswordField = new JPasswordField();
    private final JPasswordField confirmPasswordField = new JPasswordField();
    private final ErrorLabels errorLabels = new ErrorLabels();

    /** Builds the two cards: account details and change password. */
    public ProfilePanel(AppServices services, User user) {
        super(new BorderLayout(0, Theme.GAP));
        this.services = services;
        this.userId = user.getId();
        UiHelper.pagePadding(this);
        add(UiHelper.heading("My Profile", "Available to every role."), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, Theme.GAP, 0));
        cards.setOpaque(false);
        cards.add(buildDetailsCard());
        cards.add(buildPasswordCard());
        // NORTH keeps the cards at their natural height
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(cards, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
    }

    private JPanel buildDetailsCard() {
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, Theme.SMALL_GAP));
        addField(fields, Constants.FIELD_FULL_NAME, fullNameField);
        addField(fields, Constants.FIELD_EMAIL, emailField);
        addField(fields, Constants.FIELD_PHONE, phoneField);
        usernameField.setEditable(false);
        addField(fields, Constants.FIELD_USERNAME, usernameField);
        JButton saveButton = Theme.primaryButton("Save changes");
        saveButton.addActionListener(e -> saveDetails());
        return makeCard("Account details", fields, saveButton);
    }

    private JPanel buildPasswordCard() {
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, Theme.SMALL_GAP));
        addField(fields, Constants.FIELD_CURRENT_PASSWORD, currentPasswordField);
        addField(fields, Constants.FIELD_NEW_PASSWORD, newPasswordField);
        addField(fields, Constants.FIELD_CONFIRM_PASSWORD, confirmPasswordField);
        JButton updateButton = Theme.primaryButton("Update password");
        updateButton.addActionListener(e -> changePassword());
        return makeCard("Change password", fields, updateButton);
    }

    // Heading on top, fields in the middle, button at the bottom
    private JPanel makeCard(String heading, JPanel fields, JButton button) {
        fields.setOpaque(false);
        JPanel card = new JPanel(new BorderLayout(0, Theme.GAP));
        card.add(UiHelper.fieldLabel(heading), BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);
        return UiHelper.card(card);
    }

    private void addField(JPanel fields, String label, JTextField field) {
        fields.add(UiHelper.fieldBlock(label, field, errorLabels.create(label)));
    }

    @Override
    public void refresh() {
        try {
            User user = services.getUserService().findById(userId);
            fullNameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            phoneField.setText(user.getPhone());
            usernameField.setText(user.getUsername());
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    private void saveDetails() {
        errorLabels.clear();
        try {
            User user = services.getUserService().updateProfile(userId, fullNameField.getText(),
                    emailField.getText(), phoneField.getText());
            MainFrame frame = (MainFrame) SwingUtilities.getWindowAncestor(this);
            frame.updateHeader(user);
            UiHelper.showInfo(this, "Your details were saved.");
        } catch (ValidationException e) {
            errorLabels.show(this, e);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    private void changePassword() {
        errorLabels.clear();
        try {
            services.getAuthService().changePassword(userId,
                    new String(currentPasswordField.getPassword()),
                    new String(newPasswordField.getPassword()),
                    new String(confirmPasswordField.getPassword()));
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
            UiHelper.showInfo(this, "Your password was changed.");
        } catch (ValidationException e) {
            errorLabels.show(this, e);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
