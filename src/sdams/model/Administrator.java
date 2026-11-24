package sdams.model;

import java.util.List;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * An administrator: manages staff, students and payment records.
 *
 * @author Player H
 */
public class Administrator extends User { // OOP: inheritance

    /** Creates the user. */
    public Administrator(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status) {
        super(id, username, passwordHash, fullName, email, phone, status);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.STAFF, MenuItem.STUDENTS,
                MenuItem.PAYMENT_RECORDS);
    }
}
