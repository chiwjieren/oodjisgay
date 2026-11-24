package sdams.exception;

/**
 * Thrown when an action breaks a rule, e.g. booking a full class.
 *
 * @author Player H
 */
public class BusinessRuleException extends SdamsException {

    /** Creates the exception with a message for the user. */
    public BusinessRuleException(String message) {
        super(message);
    }
}
