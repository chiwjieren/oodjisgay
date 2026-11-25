package sdams.view.admin;

import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Student;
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
        "Student ID", "Full name", "Username", "Email", "Phone", "Belt level", "Status"
    };

    /** Builds the screen. */
    public StudentsPanel(UserService userService) {
        super("Students", "Create, view, search, update and delete students.",
                COLUMNS, "students", "Add student", userService);
    }

    @Override
    protected List<User> loadUsers() throws SdamsException {
        return getUserService().getByRole(Role.STUDENT);
    }

    @Override
    protected String[] toRow(User user) {
        String belt = "";
        // OOP: instanceof + downcast - the list holds Users, but only a Student has a belt
        if (user instanceof Student student) {
            belt = student.getBeltLevel().getDisplayName();
        }
        return new String[] {user.getId(), user.getFullName(), user.getUsername(), user.getEmail(),
            user.getPhone(), belt, user.getStatus().getDisplayName()};
    }

    @Override
    protected UserFormDialog createDialog(User user) {
        return new StudentFormDialog(this, getUserService(), user);
    }
}
