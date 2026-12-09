package sdams.view.admin;

import java.awt.Component;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.view.common.UserFormDialog;

/**
 * Add or edit a student account.
 *
 * @author Player H
 */
public class StudentFormDialog extends UserFormDialog { // OOP: inheritance

    /** student is null for Add, or the student to edit. */
    public StudentFormDialog(Component parent, UserService userService, User student) {
        super(parent, student == null ? "Add Student" : "Edit Student", userService, student);
    }

    // OOP: overriding - students have no extra fields, so this stays empty
    @Override
    protected void addRoleFields() {
    }

    @Override
    protected Role getSelectedRole() {
        return Role.STUDENT;
    }

    @Override
    protected String getExtraValue() {
        return "";
    }
}
