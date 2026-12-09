package sdams.service;

import sdams.exception.BusinessRuleException;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.OnlinePayment;
import sdams.model.enums.PaymentMethod;
import sdams.model.interfaces.PaymentGateway;
import sdams.util.Constants;

/**
 * Runs an online payment: opens the page, checks it, and saves the result as PAID or FAILED.
 *
 * @author Player C
 */
public class OnlinePaymentService { // EXTRA: online payment with QR code

    private final PaymentGateway gateway; // OOP: polymorphism - Stripe in the app, a fake one in the tests
    private final BookingService bookingService;
    private final ClassService classService;
    private final PaymentService paymentService;

    /** Uses the gateway for the money and the other services for the records. */
    public OnlinePaymentService(PaymentGateway gateway, BookingService bookingService, ClassService classService,
            PaymentService paymentService) {
        this.gateway = gateway;
        this.bookingService = bookingService;
        this.classService = classService;
        this.paymentService = paymentService;
    }

    /** Returns true if this method is paid online. Cash never is, and nothing is without a gateway key. */
    public boolean isOnline(PaymentMethod method) throws SdamsException {
        return method != PaymentMethod.CASH && gateway.isReady();
    }

    /** Creates the payment page for one of the student's unpaid bookings. Nothing is saved yet. */
    public OnlinePayment start(String bookingId, String studentId, PaymentMethod method) throws SdamsException {
        Booking booking = bookingService.findOwnActiveBooking(bookingId, studentId);
        if (paymentService.isPaid(bookingId)) {
            throw new BusinessRuleException(Constants.MSG_ALREADY_PAID);
        }
        ClassSession classSession = classService.findById(booking.getClassId());
        return gateway.createPage(booking, classSession.toString(), classSession.getFee(), method);
    }

    /** Asks the gateway. If the student has paid, saves the payment as PAID and returns true. */
    public boolean checkPaid(OnlinePayment online) throws SdamsException {
        if (!gateway.isPaid(online.getPageId())) {
            return false;
        }
        paymentService.pay(online.getBooking(), online.getAmount(), online.getMethod());
        return true;
    }

    /** Stops an unpaid payment and saves it as FAILED. Returns true if it turned out to be paid after all. */
    public boolean cancel(OnlinePayment online) throws SdamsException {
        if (checkPaid(online)) {
            return true;
        }
        gateway.closePage(online.getPageId()); // closed first, so the link can't be paid later
        paymentService.addFailed(online.getBooking(), online.getAmount(), online.getMethod());
        return false;
    }
}
