package sdams.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.Payment;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

/**
 * Records payments for bookings in payments.txt.
 *
 * @author Player C
 */
public class PaymentService extends BaseService<Payment> { // OOP: inheritance

    private static final int FIELD_COUNT = 7;

    /** Uses payments.txt and the PY prefix. */
    public PaymentService(FileHandler fileHandler) {
        super(fileHandler, Constants.PAYMENTS_FILE, Constants.PAYMENT_PREFIX);
    }

    @Override
    protected Payment parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new Payment(parts[0], parts[1], parts[2], Double.parseDouble(parts[3]),
                PaymentMethod.valueOf(parts[4]), DateUtil.parseDate(parts[5]),
                PaymentStatus.valueOf(parts[6]));
    }

    /** Returns payments between two dates (inclusive). A null date means no limit on that side. */
    public List<Payment> filterByDate(LocalDate from, LocalDate to) throws SdamsException {
        List<Payment> results = new ArrayList<>();
        for (Payment payment : getAll()) {
            LocalDate date = payment.getPaymentDate();
            boolean afterFrom = from == null || !date.isBefore(from);
            boolean beforeTo = to == null || !date.isAfter(to);
            if (afterFrom && beforeTo) {
                results.add(payment);
            }
        }
        return results;
    }

    /** Sets the payment of a booking to REFUNDED. A booking that was never paid needs nothing. */
    public void refundForBooking(String bookingId) throws SdamsException {
        for (Payment payment : getAll()) {
            if (payment.getBookingId().equals(bookingId) && payment.isPaid()) {
                payment.setStatus(PaymentStatus.REFUNDED);
                update(payment);
            }
        }
    }
}
