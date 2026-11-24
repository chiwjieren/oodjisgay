package sdams.model;

import java.util.List;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * The academy manager: manages administrators and views reports.
 *
 * @author Player H
 */
public class Manager extends User { // OOP: inheritance

    /** Creates the user. */
    public Manager(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status) {
        super(id, username, passwordHash, fullName, email, phone, status);
    }

    @Override
    public Role getRole() {
        return Role.MANAGER;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.ADMINISTRATORS, MenuItem.STAFF_REPORT,
                MenuItem.REVENUE_REPORT);
    }
}
