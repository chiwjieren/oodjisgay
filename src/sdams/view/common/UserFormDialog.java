package sdams.view.common;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;
import sdams.service.UserService;
import sdams.util.Constants;

/**
 * Add or edit a user account. Staff, student and administrator dialogs extend this
 * and only add their own role fields.
 *
 * @author Player H
 */
public abstract class UserFormDialog extends BaseFormDialog { // OOP: inheritance + abstract class

    private final UserService userService;
    private final User existingUser; // null when adding a new user
    private final JTextField fullNameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<UserStatus> statusBox = new JComboBox<>(UserStatus.values());

    /** existingUser is null for Add, or the user to edit. */
    protected UserFormDialog(Component parent, String title, UserService userService, User existingUser) {
        super(parent, title);
        this.userService = userService;
        this.existingUser = existingUser;
    }

    /** Adds the fields only this role has (e.g. belt level). */
    protected abstract void addRoleFields();

    /** Returns the role to save. */
    protected abstract Role getSelectedRole();

    /** Returns the value for the extra column (discipline, belt level or empty). */
    protected abstract String getExtraValue();

    /** Fills the role fields when editing. Roles without extra fields keep this empty version. */
    protected void loadRoleFields(User user) {
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_FULL_NAME, fullNameField);
        addField(Constants.FIELD_USERNAME, usernameField);
        addField(Constants.FIELD_EMAIL, emailField);
        addField(Constants.FIELD_PHONE, phoneField);
        addRoleFields(); // OOP: polymorphism - each dialog adds different fields here
        addField(Constants.FIELD_PASSWORD, passwordField);
        addField(Constants.FIELD_STATUS, statusBox);
        if (existingUser != null) {
            loadUser(existingUser);
        }
    }

    // Username and password can't be changed here; the user changes the password in My Profile
    private void loadUser(User user) {
        fullNameField.setText(user.getFullName());
        usernameField.setText(user.getUsername());
        usernameField.setEnabled(false);
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhone());
        passwordField.setEnabled(false);
        passwordField.setToolTipText("The user changes their own password in My Profile.");
        statusBox.setSelectedItem(user.getStatus());
        loadRoleFields(user);
    }

    @Override
    protected void onSave() throws SdamsException {
        UserStatus status = (UserStatus) statusBox.getSelectedItem();
        if (existingUser == null) {
            userService.addUser(getSelectedRole(), fullNameField.getText(), usernameField.getText(),
                    new String(passwordField.getPassword()), emailField.getText(), phoneField.getText(),
                    status, getExtraValue());
        } else {
            userService.updateUser(existingUser.getId(), getSelectedRole(), fullNameField.getText(),
                    emailField.getText(), phoneField.getText(), status, getExtraValue());
        }
    }
}
