package sdams.model;

import sdams.model.enums.PaymentMethod;

/**
 * One online payment that is waiting for the student. It is not saved to a file:
 * when it ends, it becomes a Payment that is PAID or FAILED.
 *
 * @author Player C
 */
public class OnlinePayment {

    private final String pageId;
    private final String url;
    private final Booking booking; // OOP: association
    private final double amount;
    private final PaymentMethod method;

    /** Creates the payment. pageId and url come from the gateway. */
    public OnlinePayment(String pageId, String url, Booking booking, double amount, PaymentMethod method) {
        this.pageId = pageId;
        this.url = url;
        this.booking = booking;
        this.amount = amount;
        this.method = method;
    }

    /** Returns the gateway's ID for the payment page. */
    public String getPageId() {
        return pageId;
    }

    /** Returns the link of the payment page. */
    public String getUrl() {
        return url;
    }

    /** Returns the booking being paid. */
    public Booking getBooking() {
        return booking;
    }

    /** Returns the amount in RM. */
    public double getAmount() {
        return amount;
    }

    /** Returns the payment method. */
    public PaymentMethod getMethod() {
        return method;
    }
}
