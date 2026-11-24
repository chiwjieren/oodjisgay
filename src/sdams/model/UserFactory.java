package sdams.model;

import sdams.exception.FileFormatException;
import sdams.model.enums.BeltLevel;
import sdams.model.enums.Discipline;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;

/**
 * Builds the right User subclass for a role.
 *
 * @author Player H
 */
public final class UserFactory { // OOP: factory method

    private static final int FIELD_COUNT = 9;

    private UserFactory() {
    }

    /** Returns a Manager, Student, ... depending on the role. The caller just sees a User. */
    public static User create(Role role, String id, String username, String passwordHash,
            String fullName, String email, String phone, UserStatus status, String extra) {
        // OOP: upcasting - every subclass is returned as a User
        switch (role) {
            case MANAGER:
                return new Manager(id, username, passwordHash, fullName, email, phone, status);
            case ADMIN:
                return new Administrator(id, username, passwordHash, fullName, email, phone, status);
            case INSTRUCTOR:
                return new Instructor(id, username, passwordHash, fullName, email, phone, status,
                        Discipline.valueOf(extra));
            case STUDENT:
                return new Student(id, username, passwordHash, fullName, email, phone, status,
                        BeltLevel.valueOf(extra));
            case FACILITIES:
                return new FacilitiesOfficer(id, username, passwordHash, fullName, email, phone, status);
            case ATTENDANCE:
                return new AttendanceOfficer(id, username, passwordHash, fullName, email, phone, status);
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    /** Builds a user from the parts of one users.txt line. */
    public static User fromFileLine(String[] parts) throws FileFormatException {
        if (parts.length != FIELD_COUNT) {
            throw new FileFormatException("Expected " + FIELD_COUNT + " fields but found " + parts.length + ".");
        }
        try {
            Role role = Role.valueOf(parts[1]);
            UserStatus status = UserStatus.valueOf(parts[7]);
            return create(role, parts[0], parts[2], parts[3], parts[4], parts[5], parts[6], status, parts[8]);
        } catch (IllegalArgumentException e) {
            // valueOf throws this for an unknown role, status, discipline or belt
            throw new FileFormatException("Unknown value in line: " + e.getMessage());
        }
    }
}
