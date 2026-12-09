package sdams.view.admin;

import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.view.common.UserFormDialog;
import sdams.view.common.UserTablePanel;

/**
 * Administrator: manage student accounts.
 *
 * @author Player H
 */
public class StudentsPanel extends UserTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Student ID", "Full name", "Username", "Email", "Phone", "Status"
    };

    /** Builds the screen. */
    public StudentsPanel(UserService userService) {
        super("Students", COLUMNS, "students", "Add student", userService);
    }

    @Override
    protected List<User> loadUsers() throws SdamsException {
        return getUserService().getByRole(Role.STUDENT);
    }

    @Override
    protected String[] toRow(User user) {
        return new String[] {user.getId(), user.getFullName(), user.getUsername(), user.getEmail(),
            user.getPhone(), user.getStatus().getDisplayName()};
    }

    @Override
    protected UserFormDialog createDialog(User user) {
        return new StudentFormDialog(this, getUserService(), user);
    }
}
