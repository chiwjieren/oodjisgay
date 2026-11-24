package sdams.model;

import java.util.List;
import sdams.model.enums.BeltLevel;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * A student: books classes, pays and rates instructors.
 *
 * @author Player C
 */
public class Student extends User { // OOP: inheritance

    private BeltLevel beltLevel;

    /** Creates the student. */
    public Student(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status, BeltLevel beltLevel) {
        super(id, username, passwordHash, fullName, email, phone, status);
        this.beltLevel = beltLevel;
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.BOOK_CLASSES, MenuItem.MY_BOOKINGS,
                MenuItem.PAYMENTS, MenuItem.RATE_INSTRUCTOR);
    }

    // OOP: overriding - students save their belt level in the extra column
    @Override
    public String getExtra() {
        return beltLevel.name();
    }

    /** Returns the belt level. */
    public BeltLevel getBeltLevel() {
        return beltLevel;
    }

    /** Sets the belt level. */
    public void setBeltLevel(BeltLevel beltLevel) {
        this.beltLevel = beltLevel;
    }
}
