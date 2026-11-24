package sdams.exception;

/**
 * Thrown when no record has the requested ID.
 *
 * @author Player H
 */
public class RecordNotFoundException extends SdamsException {

    /** Creates the exception with a message for the user. */
    public RecordNotFoundException(String message) {
        super(message);
    }
}
