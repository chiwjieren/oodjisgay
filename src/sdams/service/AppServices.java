package sdams.service;

import sdams.util.FileHandler;

/**
 * Creates every service once and hands them to the screens.
 *
 * @author Player H
 */
public class AppServices {

    // OOP: composition - the app's services live here
    private final UserService userService;
    private final AuthService authService;

    /** Creates all services with one shared FileHandler. */
    public AppServices(FileHandler fileHandler) {
        userService = new UserService(fileHandler);
        authService = new AuthService(userService);
    }

    /** Returns the user service. */
    public UserService getUserService() {
        return userService;
    }

    /** Returns the auth service. */
    public AuthService getAuthService() {
        return authService;
    }
}
