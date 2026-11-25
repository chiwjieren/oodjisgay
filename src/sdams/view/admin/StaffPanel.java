package sdams.view.admin;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.view.common.UserFormDialog;
import sdams.view.common.UserTablePanel;

/**
 * Administrator: manage instructors, facilities officers and attendance officers.
 *
 * @author Player H
 */
public class StaffPanel extends UserTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Staff ID", "Full name", "Role", "Email", "Phone", "Status"};
    private static final Role[] STAFF_ROLES = {Role.INSTRUCTOR, Role.FACILITIES, Role.ATTENDANCE};

    private final JComboBox<String> roleFilter = addComboFilter("Role", STAFF_ROLES);

    /** Builds the screen. */
    public StaffPanel(UserService userService) {
        super("Staff", "Manage instructors, facilities officers and attendance officers.",
                COLUMNS, "staff", "Add staff", userService);
    }

    @Override
    protected List<User> loadUsers() throws SdamsException {
        List<User> results = new ArrayList<>();
        for (User user : getUserService().getStaff()) {
            if (comboMatches(roleFilter, user.getRole())) {
                results.add(user);
            }
        }
        return results;
    }

    @Override
    protected String[] toRow(User user) {
        return new String[] {user.getId(), user.getFullName(), user.getRole().getDisplayName(),
            user.getEmail(), user.getPhone(), user.getStatus().getDisplayName()};
    }

    @Override
    protected UserFormDialog createDialog(User user) {
        return new StaffFormDialog(this, getUserService(), user);
    }
}
