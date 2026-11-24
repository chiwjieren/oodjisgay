package sdams.service;

import sdams.exception.BusinessRuleException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.User;
import sdams.util.Constants;
import sdams.util.PasswordHasher;
import sdams.util.Session;
import sdams.util.Validator;

/**
 * Logs users in and out and changes passwords.
 *
 * @author Player H
 */
public class AuthService {

    private final UserService userService; // OOP: association - uses UserService to find users

    /** Creates the service. */
    public AuthService(UserService userService) {
        this.userService = userService;
    }

    /** Checks the username and password and starts the session. */
    public User login(String username, String password) throws SdamsException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new BusinessRuleException(Constants.MSG_LOGIN_EMPTY);
        }
        User user = userService.findByUsername(username.trim());
        if (user == null || !user.getPasswordHash().equals(PasswordHasher.hash(password))) {
            throw new BusinessRuleException(Constants.MSG_LOGIN_FAILED);
        }
        if (!user.isActive()) {
            throw new BusinessRuleException(Constants.MSG_ACCOUNT_INACTIVE);
        }
        Session.start(user);
        return user;
    }

    /** Ends the session. */
    public void logout() {
        Session.end();
    }

    /** Changes a password after checking the current one. */
    public void changePassword(String userId, String currentPassword, String newPassword,
            String confirmPassword) throws SdamsException {
        User user = userService.findById(userId);
        if (!user.getPasswordHash().equals(PasswordHasher.hash(currentPassword))) {
            throw new ValidationException(Constants.FIELD_CURRENT_PASSWORD, Constants.MSG_WRONG_PASSWORD);
        }
        Validator.requirePassword(Constants.FIELD_NEW_PASSWORD, newPassword);
        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException(Constants.FIELD_CONFIRM_PASSWORD, Constants.MSG_PASSWORD_MISMATCH);
        }
        userService.updatePassword(userId, newPassword);
    }
}
