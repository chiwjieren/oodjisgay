package sdams.exception;

/**
 * Base class for every error SDAMS shows to the user.
 *
 * @author Player H
 */
public abstract class SdamsException extends Exception { // OOP: abstract class + inheritance

    /** Creates the exception with a message for the user. */
    protected SdamsException(String message) {
        super(message);
    }
}
