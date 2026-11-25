package sdams.view.common;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.service.UserService;
import sdams.util.Constants;

/**
 * A table of user accounts with Add, Edit and Delete buttons.
 * The Staff, Students and Administrators screens extend this.
 *
 * @author Player H
 */
public abstract class UserTablePanel extends BaseTablePanel { // OOP: inheritance + abstract class

    private final UserService userService;

    /** Builds the screen and its three buttons. */
    protected UserTablePanel(String title, String subtitle, String[] columnNames, String itemName,
            String addButtonText, UserService userService) {
        super(title, subtitle, columnNames, itemName);
        this.userService = userService;
        addButton(Theme.primaryButton(addButtonText)).addActionListener(e -> addUser());
        addButton(Theme.plainButton(Constants.BUTTON_EDIT_SELECTED)).addActionListener(e -> editUser());
        addButton(Theme.dangerButton(Constants.BUTTON_DELETE_SELECTED)).addActionListener(e -> deleteUser());
    }

    /** Returns the users this screen shows, after its own filters. */
    protected abstract List<User> loadUsers() throws SdamsException;

    /** Turns one user into a table row. The first cell must be the ID. */
    protected abstract String[] toRow(User user);

    /** Returns the Add dialog (user is null) or the Edit dialog. */
    protected abstract UserFormDialog createDialog(User user);

    /** Returns the user service. */
    protected UserService getUserService() {
        return userService;
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (User user : loadUsers()) {
            if (user.matches(keyword)) {
                rows.add(toRow(user)); // OOP: polymorphism - each screen builds its own row
            }
        }
        return rows;
    }

    private void addUser() {
        if (createDialog(null).open()) {
            refresh();
        }
    }

    private void editUser() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            if (createDialog(userService.findById(id)).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    // Soft delete: the account becomes INACTIVE, so bookings and payments keep their owner
    private void deleteUser() {
        String id = getSelectedId();
        if (id == null || !UiHelper.confirm(this, Constants.MSG_CONFIRM_DEACTIVATE)) {
            return;
        }
        try {
            userService.deactivateUser(id);
            refresh();
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
