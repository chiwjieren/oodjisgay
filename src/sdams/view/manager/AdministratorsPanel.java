package sdams.view.manager;

import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.view.common.UserFormDialog;
import sdams.view.common.UserTablePanel;

/**
 * Manager: create, view, search, update and delete administrators.
 *
 * @author Player H
 */
public class AdministratorsPanel extends UserTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Admin ID", "Full name", "Username", "Email", "Phone", "Status"};

    /** Builds the screen. */
    public AdministratorsPanel(UserService userService) {
        super("Administrators", "Create, view, search, update and delete administrators.",
                COLUMNS, "administrators", "Add administrator", userService);
    }

    @Override
    protected List<User> loadUsers() throws SdamsException {
        return getUserService().getByRole(Role.ADMIN);
    }

    @Override
    protected String[] toRow(User user) {
        return new String[] {user.getId(), user.getFullName(), user.getUsername(), user.getEmail(),
            user.getPhone(), user.getStatus().getDisplayName()};
    }

    @Override
    protected UserFormDialog createDialog(User user) {
        return new AdministratorFormDialog(this, getUserService(), user);
    }
}
