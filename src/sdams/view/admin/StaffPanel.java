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
    private static final String ALL_STAFF = "All staff";

    private final JComboBox<String> roleFilter = new JComboBox<>(new String[] {
        ALL_STAFF, Role.INSTRUCTOR.getDisplayName(), Role.FACILITIES.getDisplayName(),
        Role.ATTENDANCE.getDisplayName()
    });

    /** Builds the screen. */
    public StaffPanel(UserService userService) {
        super("Staff", "Manage instructors, facilities officers and attendance officers.",
                COLUMNS, "staff", "Add staff", userService);
        addFilter("Role", roleFilter);
        roleFilter.addActionListener(e -> refresh());
    }

    @Override
    protected List<User> loadUsers() throws SdamsException {
        String selectedRole = (String) roleFilter.getSelectedItem();
        List<User> results = new ArrayList<>();
        for (User user : getUserService().getStaff()) {
            if (ALL_STAFF.equals(selectedRole) || user.getRole().getDisplayName().equals(selectedRole)) {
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

    @Override
    protected void clearFilters() {
        roleFilter.setSelectedIndex(0);
    }
}
