package sdams.model;

import java.util.List;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * A student: books classes, pays and rates instructors.
 *
 * @author Player C
 */
public class Student extends User { // OOP: inheritance

    /** Creates the student. */
    public Student(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status) {
        super(id, username, passwordHash, fullName, email, phone, status);
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.BOOK_CLASSES, MenuItem.MY_BOOKINGS,
                MenuItem.MY_ATTENDANCE, MenuItem.PAYMENTS, MenuItem.RATE_INSTRUCTOR);
    }
}
