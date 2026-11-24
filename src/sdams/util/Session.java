package sdams.util;

import sdams.model.User;

/**
 * Remembers who is logged in.
 *
 * @author Player H
 */
public final class Session {

    private static User currentUser; // OOP: static - one session for the whole app

    private Session() {
    }

    /** Called after a successful login. */
    public static void start(User user) {
        currentUser = user;
    }

    /** Called on logout. */
    public static void end() {
        currentUser = null;
    }

    /** Returns the logged-in user, or null if nobody is logged in. */
    public static User getCurrentUser() {
        return currentUser;
    }
}
