package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;

/**
 * The payment for one booking. The revenue report is built from these.
 *
 * @author Player C
 */
public class Payment extends BaseEntity { // OOP: inheritance

    private final String bookingId; // OOP: association by ID
    private final String studentId;
    private final double amount;
    private final PaymentMethod method;
    private final LocalDate paymentDate;
    private PaymentStatus status;

    // OOP: constructor overloading + this(...) - a new payment is dated today and PAID
    /** Creates a new payment. */
    public Payment(String id, String bookingId, String studentId, double amount, PaymentMethod method) {
        this(id, bookingId, studentId, amount, method, LocalDate.now(), PaymentStatus.PAID);
    }

    /** Creates a payment loaded from the file. */
    public Payment(String id, String bookingId, String studentId, double amount, PaymentMethod method,
            LocalDate paymentDate, PaymentStatus status) {
        super(id);
        this.bookingId = bookingId;
        this.studentId = studentId;
        this.amount = amount;
        this.method = method;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    /** Returns true if the money was kept (not refunded). */
    public boolean isPaid() {
        return status == PaymentStatus.PAID;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), bookingId, studentId,
                MoneyUtil.formatAmount(amount), method.name(), DateUtil.formatDate(paymentDate),
                status.name());
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || bookingId.toLowerCase().contains(keyword)
                || studentId.toLowerCase().contains(keyword);
    }

    /** Returns the booking ID. */
    public String getBookingId() {
        return bookingId;
    }

    /** Returns the student's user ID. */
    public String getStudentId() {
        return studentId;
    }

    /** Returns the amount. */
    public double getAmount() {
        return amount;
    }

    /** Returns the payment method. */
    public PaymentMethod getMethod() {
        return method;
    }

    /** Returns the payment date. */
    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    /** Returns the status. */
    public PaymentStatus getStatus() {
        return status;
    }

    /** Sets the status, e.g. REFUNDED when the booking is cancelled. */
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}
