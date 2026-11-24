package sdams.model;

import java.util.List;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * Looks after equipment and facility problems.
 *
 * @author Player J
 */
public class FacilitiesOfficer extends User { // OOP: inheritance

    /** Creates the user. */
    public FacilitiesOfficer(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status) {
        super(id, username, passwordHash, fullName, email, phone, status);
    }

    @Override
    public Role getRole() {
        return Role.FACILITIES;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.EQUIPMENT_INVENTORY,
                MenuItem.MANAGE_PROBLEMS, MenuItem.STOCK_REPORT);
    }
}
