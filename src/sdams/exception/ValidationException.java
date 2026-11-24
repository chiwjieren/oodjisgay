package sdams.exception;

/**
 * Thrown when a form field has a bad value. Knows which field failed.
 *
 * @author Player H
 */
public class ValidationException extends SdamsException {

    private final String fieldName;

    /** Creates the exception for one field. */
    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    /** Returns the label of the field that failed. */
    public String getFieldName() {
        return fieldName;
    }
}
