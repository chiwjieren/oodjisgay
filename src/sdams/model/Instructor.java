package sdams.model;

import java.util.List;
import sdams.model.enums.Discipline;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * An instructor: runs classes, reports facility problems, sees ratings.
 *
 * @author Player J
 */
public class Instructor extends User { // OOP: inheritance

    private Discipline discipline;

    /** Creates the instructor. */
    public Instructor(String id, String username, String passwordHash, String fullName,
            String email, String phone, UserStatus status, Discipline discipline) {
        super(id, username, passwordHash, fullName, email, phone, status);
        this.discipline = discipline;
    }

    @Override
    public Role getRole() {
        return Role.INSTRUCTOR;
    }

    // OOP: polymorphism - each role returns its own menu
    @Override
    public List<MenuItem> getMenuItems() {
        return List.of(MenuItem.DASHBOARD, MenuItem.MY_CLASSES, MenuItem.REPORT_PROBLEMS,
                MenuItem.MY_RATINGS);
    }

    // OOP: overriding - instructors save their discipline in the extra column
    @Override
    public String getExtra() {
        return discipline.name();
    }

    /** Returns the discipline. */
    public Discipline getDiscipline() {
        return discipline;
    }

    /** Sets the discipline. */
    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }
}
