package sdams.view.student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.OnlinePayment;
import sdams.model.Payment;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.DateField;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Student: every booking with its payment status. Unpaid and failed ones can be paid from here.
 *
 * @author Player C
 */
public class PaymentsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Booking ID", "Class", "Class date", "Amount", "Method", "Status"};
    private static final Object[] STATUSES = {
        Constants.STATUS_UNPAID, PaymentStatus.FAILED, PaymentStatus.PAID, PaymentStatus.REFUNDED
    };

    private final AppServices services;
    private final String studentId;
    private final DateField fromField = addDateFilter(Constants.FIELD_FROM);
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, STATUSES);

    /** Builds the payment list for one student. */
    public PaymentsPanel(AppServices services, String studentId) {
        super("Payments", COLUMNS, "bookings");
        this.services = services;
        this.studentId = studentId;
        addButton(Theme.primaryButton("Pay")).addActionListener(e -> openPayment());
        onDoubleClick(() -> openPayment());
    }

    // Paid and refunded bookings only show a message; the others can be paid
    private void openPayment() {
        String bookingId = getSelectedId();
        if (bookingId == null) {
            return;
        }
        try {
            Payment payment = services.getPaymentService().findLatest(bookingId);
            if (payment != null && payment.getStatus() != PaymentStatus.FAILED) {
                showFinished(payment);
                return;
            }
            Booking booking = services.getBookingService().findOwnActiveBooking(bookingId, studentId);
            PayDialog dialog = new PayDialog(this, services.getClassService().findById(booking.getClassId()));
            if (dialog.open()) {
                pay(booking, dialog.getMethod());
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    private void showFinished(Payment payment) {
        String format = Constants.MSG_YOU_PAID;
        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            format = Constants.MSG_YOU_WERE_REFUNDED;
        }
        UiHelper.showInfo(this, String.format(format, MoneyUtil.formatMoney(payment.getAmount()),
                payment.getMethod().getDisplayName(), DateUtil.formatDate(payment.getPaymentDate())));
    }

    private void pay(Booking booking, PaymentMethod method) throws SdamsException {
        boolean paid = true;
        if (services.getOnlinePaymentService().isOnline(method)) {
            paid = payOnline(booking, method);
        } else {
            services.getBookingService().payBooking(booking.getId(), studentId, method);
        }
        refresh();
        if (paid) {
            UiHelper.showInfo(this, Constants.MSG_PAID);
        } else {
            UiHelper.showError(this, Constants.MSG_PAY_FAILED);
        }
    }

    // EXTRA: online payment - the QR window saves the result and says if it was paid
    private boolean payOnline(Booking booking, PaymentMethod method) throws SdamsException {
        OnlinePayment online = services.getOnlinePaymentService().start(booking.getId(), studentId, method);
        return new QrPaymentDialog(this, services.getOnlinePaymentService(), online).open();
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        LocalDate from = fromField.getDate();
        List<String[]> rows = new ArrayList<>();
        for (Booking booking : services.getBookingService().getByStudent(studentId)) {
            Payment payment = services.getPaymentService().findLatest(booking.getId());
            boolean refunded = payment != null && payment.getStatus() == PaymentStatus.REFUNDED;
            ClassSession classSession = services.getClassService().findOrNull(booking.getClassId());
            if (classSession == null || (!booking.isBooked() && !refunded)) {
                continue; // a cancelled booking only matters here if money was returned
            }
            String[] row = toRow(booking, classSession, payment);
            boolean afterFrom = from == null || !classSession.getDate().isBefore(from);
            if (afterFrom && comboMatches(statusFilter, row[row.length - 1]) && rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }

    // Before the first payment there is no method, and the amount is the class fee
    private String[] toRow(Booking booking, ClassSession classSession, Payment payment) {
        double amount = classSession.getFee();
        String method = Constants.NONE;
        String status = Constants.STATUS_UNPAID;
        if (payment != null) {
            method = payment.getMethod().getDisplayName();
            status = payment.getStatus().name();
            if (payment.getStatus() != PaymentStatus.FAILED) {
                amount = payment.getAmount(); // what was really paid
            }
        }
        return new String[] {booking.getId(), classSession.getTitle().toString(),
            DateUtil.formatDate(classSession.getDate()), MoneyUtil.formatMoney(amount), method, status};
    }
}
