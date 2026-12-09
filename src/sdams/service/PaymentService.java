package sdams.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;
import sdams.util.Validator;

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

    /** Pays for a booking. Each booking can be paid once. */
    public Payment pay(Booking booking, double amount, PaymentMethod method) throws SdamsException {
        Validator.requireSelected(Constants.FIELD_PAYMENT_METHOD, method);
        if (!booking.isBooked()) {
            throw new BusinessRuleException(Constants.MSG_BOOKING_CANCELLED);
        }
        if (isPaid(booking.getId())) {
            throw new BusinessRuleException(Constants.MSG_ALREADY_PAID);
        }
        Payment payment = new Payment(nextId(), booking.getId(), booking.getStudentId(), amount, method);
        add(payment);
        return payment;
    }

    /** Saves an online payment that was not completed. The booking stays unpaid, so it can be tried again. */
    public void addFailed(Booking booking, double amount, PaymentMethod method) throws SdamsException {
        add(new Payment(nextId(), booking.getId(), booking.getStudentId(), amount, method,
                LocalDate.now(), PaymentStatus.FAILED));
    }

    /** Returns the booking's newest payment, or null if nobody has tried to pay yet. */
    public Payment findLatest(String bookingId) throws SdamsException {
        Payment latest = null;
        for (Payment payment : getAll()) {
            if (payment.getBookingId().equals(bookingId)) {
                latest = payment; // new payments are added at the end of the file
            }
        }
        return latest;
    }

    /** Returns true if the booking has a PAID payment. */
    public boolean isPaid(String bookingId) throws SdamsException {
        for (Payment payment : getAll()) {
            if (payment.getBookingId().equals(bookingId) && payment.isPaid()) {
                return true;
            }
        }
        return false;
    }

    /** Returns every payment made by one student. */
    public List<Payment> getByStudent(String studentId) throws SdamsException {
        List<Payment> results = new ArrayList<>();
        for (Payment payment : getAll()) {
            if (payment.getStudentId().equals(studentId)) {
                results.add(payment);
            }
        }
        return results;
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
