package sdams.exception;

/**
 * Thrown when the online payment gateway refuses a request or can't be reached.
 *
 * @author Player C
 */
public class PaymentGatewayException extends SdamsException { // OOP: inheritance

    /** Creates the exception with a message for the user. */
    public PaymentGatewayException(String message) {
        super(message);
    }
}
