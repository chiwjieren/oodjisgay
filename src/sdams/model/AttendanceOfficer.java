package sdams.model;

import java.util.List;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * Marks and reports class attendance.
 *
 * @author Player C
 */
public class AttendanceOfficer extends User { // OOP: inheritance

    /** Creates the user. */
    public AttendanceOfficer(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status) {
        super(id, username, passwordHash, fullName, email, phone, status);
    }

    @Override
    public Role getRole() {
        return Role.ATTENDANCE;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.TAKE_ATTENDANCE,
                MenuItem.ATTENDANCE_RECORDS, MenuItem.ATTENDANCE_REPORT);
    }
}
