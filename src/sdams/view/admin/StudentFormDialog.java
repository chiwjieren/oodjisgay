package sdams.view.admin;

import java.awt.Component;
import javax.swing.JComboBox;
import sdams.model.Student;
import sdams.model.User;
import sdams.model.enums.BeltLevel;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.util.Constants;
import sdams.view.common.UserFormDialog;

/**
 * Add or edit a student account.
 *
 * @author Player H
 */
public class StudentFormDialog extends UserFormDialog { // OOP: inheritance

    private final JComboBox<BeltLevel> beltBox = new JComboBox<>(BeltLevel.values());

    /** student is null for Add, or the student to edit. */
    public StudentFormDialog(Component parent, UserService userService, User student) {
        super(parent, student == null ? "Add Student" : "Edit Student", userService, student);
    }

    // OOP: overriding - students have a belt level
    @Override
    protected void addRoleFields() {
        addField(Constants.FIELD_BELT_LEVEL, beltBox);
    }

    @Override
    protected void loadRoleFields(User user) {
        // OOP: instanceof + downcast - the belt level belongs to Student only
        if (user instanceof Student student) {
            beltBox.setSelectedItem(student.getBeltLevel());
        }
    }

    @Override
    protected Role getSelectedRole() {
        return Role.STUDENT;
    }

    @Override
    protected String getExtraValue() {
        BeltLevel belt = (BeltLevel) beltBox.getSelectedItem();
        return belt.name();
    }
}
