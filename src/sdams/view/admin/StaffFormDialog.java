package sdams.view.admin;

import java.awt.Component;
import javax.swing.JComboBox;
import sdams.model.Instructor;
import sdams.model.User;
import sdams.model.enums.Discipline;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.util.Constants;
import sdams.view.common.UserFormDialog;

/**
 * Add or edit an instructor, facilities officer or attendance officer.
 *
 * @author Player H
 */
public class StaffFormDialog extends UserFormDialog { // OOP: inheritance

    private static final Role[] STAFF_ROLES = {Role.INSTRUCTOR, Role.FACILITIES, Role.ATTENDANCE};

    private final JComboBox<Role> roleBox = new JComboBox<>(STAFF_ROLES);
    private final JComboBox<Discipline> disciplineBox = new JComboBox<>(Discipline.values());

    /** staff is null for Add, or the staff member to edit. */
    public StaffFormDialog(Component parent, UserService userService, User staff) {
        super(parent, staff == null ? "Add Staff" : "Edit Staff", userService, staff);
        roleBox.addActionListener(e -> updateDisciplineBox());
    }

    // OOP: overriding - staff have a role and, for instructors, a discipline
    @Override
    protected void addRoleFields() {
        addField(Constants.FIELD_ROLE, roleBox);
        addField(Constants.FIELD_DISCIPLINE, disciplineBox);
        updateDisciplineBox();
    }

    @Override
    protected void loadRoleFields(User user) {
        roleBox.setSelectedItem(user.getRole());
        // OOP: instanceof + downcast - only an Instructor has a discipline
        if (user instanceof Instructor instructor) {
            disciplineBox.setSelectedItem(instructor.getDiscipline());
        }
    }

    @Override
    protected Role getSelectedRole() {
        return (Role) roleBox.getSelectedItem();
    }

    @Override
    protected String getExtraValue() {
        if (getSelectedRole() == Role.INSTRUCTOR) {
            Discipline discipline = (Discipline) disciplineBox.getSelectedItem();
            return discipline.name();
        }
        return "";
    }

    // Only instructors have a discipline
    private void updateDisciplineBox() {
        disciplineBox.setEnabled(getSelectedRole() == Role.INSTRUCTOR);
    }
}
