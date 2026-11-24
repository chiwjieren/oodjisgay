package sdams.exception;

/**
 * Thrown when a data file can't be read or one of its lines is broken.
 *
 * @author Player H
 */
public class FileFormatException extends SdamsException {

    /** Creates the exception with a message for the user. */
    public FileFormatException(String message) {
        super(message);
    }
}
