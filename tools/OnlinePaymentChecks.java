import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.OnlinePayment;
import sdams.model.Payment;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.model.interfaces.PaymentGateway;
import sdams.service.AppServices;
import sdams.service.OnlinePaymentService;
import sdams.util.Constants;

/**
 * Dev-only: checks the online payment rules with a fake gateway, so no internet or key is needed.
 *
 * @author Player C
 */
public class OnlinePaymentChecks {

    /** A pretend Stripe. The test decides whether the page is paid. */
    public static class FakeGateway implements PaymentGateway { // OOP: polymorphism
        private boolean paid;
        private boolean closed;

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public OnlinePayment createPage(Booking booking, String description, double amount, PaymentMethod method) {
            paid = false;
            closed = false;
            return new OnlinePayment("page1", "https://example.com", booking, amount, method);
        }

        @Override
        public boolean isPaid(String pageId) {
            return paid;
        }

        @Override
        public void closePage(String pageId) {
            closed = true;
        }
    }

    private final RuleChecks log;
    private final AppServices services;
    private final FakeGateway gateway;

    /** Uses services that were created with the same fake gateway. */
    public OnlinePaymentChecks(RuleChecks log, AppServices services, FakeGateway gateway) {
        this.log = log;
        this.services = services;
        this.gateway = gateway;
    }

    /** Fails, pays, and tries to pay twice for one booking. */
    public void runAll() throws SdamsException {
        System.out.println("-- Online payment --");
        OnlinePaymentService online = services.getOnlinePaymentService();
        List<Booking> unpaid = services.getBookingService().getAllUnpaidBookings();
        if (unpaid.isEmpty()) {
            log.check("There is an unpaid booking to test with", false);
            return;
        }
        Booking booking = unpaid.get(0);
        String id = booking.getId();
        String student = booking.getStudentId();
        log.check("Card is paid online, cash is not",
                online.isOnline(PaymentMethod.CARD) && !online.isOnline(PaymentMethod.CASH));

        OnlinePayment page = online.start(id, student, PaymentMethod.E_WALLET);
        log.check("Waiting page saves nothing", !online.checkPaid(page) && !services.getPaymentService().isPaid(id));
        boolean paid = online.cancel(page);
        log.check("Cancel closes the page and saves FAILED",
                !paid && gateway.closed && lastPayment().getStatus() == PaymentStatus.FAILED);
        log.check("Booking is still unpaid after FAILED", !services.getPaymentService().isPaid(id)
                && services.getPaymentService().findLatest(id).getStatus() == PaymentStatus.FAILED);

        // The student pays and Cancel is clicked before the app noticed: the payment must count
        page = online.start(id, student, PaymentMethod.ONLINE_BANKING);
        gateway.paid = true;
        log.check("Paid just before Cancel is saved as PAID with its method", online.cancel(page)
                && lastPayment().isPaid() && lastPayment().getMethod() == PaymentMethod.ONLINE_BANKING);
        log.check("The booking now shows PAID, not FAILED", services.getPaymentService().findLatest(id).isPaid());
        try {
            online.start(id, student, PaymentMethod.CARD);
            log.failNoError("Pay twice online");
        } catch (SdamsException e) {
            log.checkMessage("Pay twice online", Constants.MSG_ALREADY_PAID, e);
        }
    }

    private Payment lastPayment() throws SdamsException {
        List<Payment> payments = services.getPaymentService().getAll();
        return payments.get(payments.size() - 1);
    }
}
