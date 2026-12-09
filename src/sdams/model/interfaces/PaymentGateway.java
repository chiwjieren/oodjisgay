package sdams.model.interfaces;

import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.OnlinePayment;
import sdams.model.enums.PaymentMethod;

/**
 * What any online payment company must be able to do. The app uses Stripe; the tests use a fake one.
 *
 * @author Player C
 */
public interface PaymentGateway { // OOP: interface

    /** Returns true if the gateway is set up on this computer. */
    boolean isReady() throws SdamsException;

    /** Creates a payment page for a booking. */
    OnlinePayment createPage(Booking booking, String description, double amount, PaymentMethod method)
            throws SdamsException;

    /** Asks the gateway whether the page has been paid. */
    boolean isPaid(String pageId) throws SdamsException;

    /** Closes the page, so it can't be paid any more. */
    void closePage(String pageId) throws SdamsException;
}
