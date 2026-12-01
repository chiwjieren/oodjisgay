package sdams.service;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.ClassSession;
import sdams.model.User;
import sdams.model.UserFactory;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;
import sdams.util.Constants;
import sdams.util.FileHandler;
import sdams.util.PasswordHasher;
import sdams.util.Validator;

/**
 * Creates, updates and finds users in users.txt.
 *
 * @author Player H
 */
public class UserService extends BaseService<User> { // OOP: inheritance

    // OOP: association - to check an instructor's classes and cancel a student's bookings
    private final ClassService classService;
    private final BookingService bookingService;

    /** Uses users.txt and the U prefix. */
    public UserService(FileHandler fileHandler, ClassService classService, BookingService bookingService) {
        super(fileHandler, Constants.USERS_FILE, Constants.USER_PREFIX);
        this.classService = classService;
        this.bookingService = bookingService;
    }

    @Override
    protected User parseLine(String[] parts) throws FileFormatException {
        return UserFactory.fromFileLine(parts);
    }

    /** Validates the form values and saves a new user. */
    public User addUser(Role role, String fullName, String username, String password, String email,
            String phone, UserStatus status, String extra) throws SdamsException {
        String cleanName = Validator.requireName(Constants.FIELD_FULL_NAME, fullName);
        String cleanUsername = Validator.requireUsername(Constants.FIELD_USERNAME, username);
        Validator.requirePassword(Constants.FIELD_PASSWORD, password);
        String cleanEmail = Validator.requireEmail(Constants.FIELD_EMAIL, email);
        String cleanPhone = Validator.requirePhone(Constants.FIELD_PHONE, phone);
        checkRoleFields(role, status, extra);
        if (findByUsername(cleanUsername) != null) {
            throw new ValidationException(Constants.FIELD_USERNAME, Constants.MSG_USERNAME_TAKEN);
        }
        User user = UserFactory.create(role, nextId(), cleanUsername, PasswordHasher.hash(password),
                cleanName, cleanEmail, cleanPhone, status, extra);
        add(user);
        return user;
    }

    /** Saves changes made in an edit dialog. Username and password stay the same. */
    public void updateUser(String id, Role role, String fullName, String email, String phone,
            UserStatus status, String extra) throws SdamsException {
        User oldUser = findById(id);
        String cleanName = Validator.requireName(Constants.FIELD_FULL_NAME, fullName);
        String cleanEmail = Validator.requireEmail(Constants.FIELD_EMAIL, email);
        String cleanPhone = Validator.requirePhone(Constants.FIELD_PHONE, phone);
        checkRoleFields(role, status, extra);
        // An instructor keeps their role, status and discipline while they have classes to teach
        if (role != Role.INSTRUCTOR || status != UserStatus.ACTIVE || !extra.equals(oldUser.getExtra())) {
            checkNoUpcomingClasses(oldUser);
        }
        // Rebuild through the factory, so a staff member can also change role
        User newUser = UserFactory.create(role, id, oldUser.getUsername(), oldUser.getPasswordHash(),
                cleanName, cleanEmail, cleanPhone, status, extra);
        update(newUser);
    }

    /** Saves the My Profile changes. */
    public User updateProfile(String id, String fullName, String email, String phone)
            throws SdamsException {
        User user = findById(id);
        user.setFullName(Validator.requireName(Constants.FIELD_FULL_NAME, fullName));
        user.setEmail(Validator.requireEmail(Constants.FIELD_EMAIL, email));
        user.setPhone(Validator.requirePhone(Constants.FIELD_PHONE, phone));
        update(user);
        return user;
    }

    /** Stores the hash of a new password. */
    public void updatePassword(String id, String newPassword) throws SdamsException {
        User user = findById(id);
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        update(user);
    }

    /** Returns the user if the account can be deactivated: still active, and no upcoming classes to teach. */
    public User findDeactivatableUser(String id) throws SdamsException {
        User user = findById(id);
        if (!user.isActive()) {
            throw new BusinessRuleException(Constants.MSG_ALREADY_INACTIVE);
        }
        checkNoUpcomingClasses(user);
        return user;
    }

    /** Soft delete: sets the account to INACTIVE so its history stays. A student's upcoming bookings are cancelled. */
    public void deactivateUser(String id) throws SdamsException {
        User user = findDeactivatableUser(id);
        if (user.getRole() == Role.STUDENT) {
            bookingService.cancelUpcomingBookings(id); // frees the seats for other students
        }
        user.setStatus(UserStatus.INACTIVE);
        update(user);
    }

    /** Returns the user with this username (any case), or null if there is none. */
    public User findByUsername(String username) throws SdamsException {
        for (User user : getAll()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    /** Returns the active users with this role, e.g. for an "assign to" drop-down. */
    public List<User> getActiveByRole(Role role) throws SdamsException {
        List<User> results = new ArrayList<>();
        for (User user : getByRole(role)) {
            if (user.isActive()) {
                results.add(user);
            }
        }
        return results;
    }

    /** Returns every user with the given role. */
    public List<User> getByRole(Role role) throws SdamsException {
        List<User> results = new ArrayList<>();
        for (User user : getAll()) {
            if (user.getRole() == role) {
                results.add(user);
            }
        }
        return results;
    }

    /** Returns the staff an administrator manages: instructors, facilities and attendance officers. */
    public List<User> getStaff() throws SdamsException {
        List<User> results = new ArrayList<>();
        for (User user : getAll()) {
            if (user.getRole().isStaff()) {
                results.add(user);
            }
        }
        return results;
    }

    /** Returns how many users in the list are ACTIVE. */
    public int countActive(List<User> users) {
        int count = 0;
        for (User user : users) {
            if (user.isActive()) {
                count++;
            }
        }
        return count;
    }

    /** Returns the user's full name, or the ID if the user no longer exists. */
    public String getName(String userId) throws SdamsException {
        User user = findOrNull(userId);
        if (user == null) {
            return userId;
        }
        return user.getFullName();
    }

    // An instructor who stops teaching would leave classes nobody can edit or cancel
    private void checkNoUpcomingClasses(User user) throws SdamsException {
        if (user.getRole() != Role.INSTRUCTOR) {
            return;
        }
        for (ClassSession classSession : classService.getUpcomingClasses()) {
            if (classSession.getInstructorId().equals(user.getId())) {
                throw new BusinessRuleException(Constants.MSG_INSTRUCTOR_HAS_CLASSES);
            }
        }
    }

    // Instructors need a discipline and students a belt level
    private void checkRoleFields(Role role, UserStatus status, String extra) throws ValidationException {
        Validator.requireSelected(Constants.FIELD_ROLE, role);
        Validator.requireSelected(Constants.FIELD_STATUS, status);
        if (role == Role.INSTRUCTOR) {
            Validator.requireText(Constants.FIELD_DISCIPLINE, extra);
        }
        if (role == Role.STUDENT) {
            Validator.requireText(Constants.FIELD_BELT_LEVEL, extra);
        }
    }

    /** Creates the default manager when there are no users, so the app is never locked. */
    public void ensureDefaultManager() throws SdamsException {
        if (getAll().isEmpty()) {
            User manager = UserFactory.create(Role.MANAGER, nextId(), Constants.DEFAULT_MANAGER_USERNAME,
                    PasswordHasher.hash(Constants.DEFAULT_MANAGER_PASSWORD), Constants.DEFAULT_MANAGER_NAME,
                    Constants.DEFAULT_MANAGER_EMAIL, Constants.DEFAULT_MANAGER_PHONE, UserStatus.ACTIVE, "");
            add(manager);
        }
    }
}
