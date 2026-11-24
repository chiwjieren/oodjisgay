package sdams.model;

import java.util.List;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;
import sdams.util.Constants;

/**
 * A person who can log in. Each role is a subclass.
 *
 * @author Player H
 */
public abstract class User extends BaseEntity { // OOP: inheritance + abstract class

    // OOP: encapsulation - private fields, only reachable through getters and setters
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String phone;
    private UserStatus status;

    /** Creates a user. Called by the role subclasses. */
    protected User(String id, String username, String passwordHash, String fullName,
                   String email, String phone, UserStatus status) {
        super(id); // OOP: super
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.status = status;
    }

    // OOP: abstract methods - each role must say what it is and what it can see
    /** Returns this user's role. */
    public abstract Role getRole();

    /** Returns the sidebar items for this role. */
    public abstract List<MenuItem> getMenuItems();

    /** Returns the value for the last column of users.txt. Empty for most roles. */
    public String getExtra() {
        return "";
    }

    /** Returns true if the user may log in. */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), getRole().name(), username, passwordHash,
                fullName, email, phone, status.name(), getExtra());
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || username.toLowerCase().contains(keyword)
                || fullName.toLowerCase().contains(keyword)
                || email.toLowerCase().contains(keyword);
    }

    /** Combo boxes show the full name. */
    @Override
    public String toString() {
        return fullName;
    }

    /** Returns the username. */
    public String getUsername() {
        return username;
    }

    /** Returns the password hash. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Sets the password hash. */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Returns the full name. */
    public String getFullName() {
        return fullName;
    }

    /** Sets the full name. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Returns the email. */
    public String getEmail() {
        return email;
    }

    /** Sets the email. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Returns the phone. */
    public String getPhone() {
        return phone;
    }

    /** Sets the phone. */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Returns the status. */
    public UserStatus getStatus() {
        return status;
    }

    /** Sets the status. */
    public void setStatus(UserStatus status) {
        this.status = status;
    }
}
