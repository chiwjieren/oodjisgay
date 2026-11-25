package sdams.view.manager;

import java.awt.Component;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.UserService;
import sdams.view.common.UserFormDialog;

/**
 * Manager: add or edit an administrator account.
 *
 * @author Player H
 */
public class AdministratorFormDialog extends UserFormDialog { // OOP: inheritance

    /** admin is null for Add, or the administrator to edit. */
    public AdministratorFormDialog(Component parent, UserService userService, User admin) {
        super(parent, admin == null ? "Add Administrator" : "Edit Administrator", userService, admin);
    }

    // OOP: overriding - administrators have no extra fields, so this stays empty
    @Override
    protected void addRoleFields() {
    }

    @Override
    protected Role getSelectedRole() {
        return Role.ADMIN;
    }

    @Override
    protected String getExtraValue() {
        return "";
    }
}
