package sdams.view.admin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Payment;
import sdams.model.enums.PaymentStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.DateField;

/**
 * Administrator: see who has paid, how they paid, and which bookings are still unpaid.
 *
 * @author Player H
 */
public class PaymentRecordsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Payment ID", "Student", "Class", "Amount", "Method", "Date", "Status"
    };
    // UNPAID isn't a saved status: it is a booking without a paid payment
    private static final Object[] STATUSES = {
        PaymentStatus.PAID, Constants.STATUS_UNPAID, PaymentStatus.FAILED, PaymentStatus.REFUNDED
    };

    private final AppServices services;
    private final DateField fromField = addDateFilter(Constants.FIELD_FROM);
    private final DateField toField = addDateFilter(Constants.FIELD_TO);
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, STATUSES);

    /** Builds the screen. It has no buttons: payment records are read-only here. */
    public PaymentRecordsPanel(AppServices services) {
        super("Payment Records", COLUMNS, "records");
        this.services = services;
        addPrintButton();
    }

    // Checked once when a date is entered; an empty table follows until the range is fixed
    @Override
    protected void checkFilters() throws ValidationException {
        LocalDate from = fromField.getDate();
        LocalDate to = toField.getDate();
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException(Constants.FIELD_TO, Constants.MSG_DATE_RANGE);
        }
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (Payment payment : services.getPaymentService().filterByDate(fromField.getDate(), toField.getDate())) {
            if (!comboMatches(statusFilter, payment.getStatus())) {
                continue;
            }
            String[] row = toRow(payment);
            // Search by payment, booking or student ID, or by any text in the row (e.g. student name)
            if (payment.matches(keyword) || rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        if (comboMatches(statusFilter, Constants.STATUS_UNPAID)) {
            addUnpaidRows(rows, keyword);
        }
        return rows;
    }

    // Unpaid bookings have no payment ID or method yet, so those cells show "-"
    private void addUnpaidRows(List<String[]> rows, String keyword) throws SdamsException {
        LocalDate from = fromField.getDate();
        LocalDate to = toField.getDate();
        for (Booking booking : services.getBookingService().getAllUnpaidBookings()) {
            LocalDate date = booking.getBookingDate();
            ClassSession classSession = services.getClassService().findOrNull(booking.getClassId());
            boolean inRange = (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
            if (classSession == null || !inRange) {
                continue; // without its class the fee is unknown
            }
            String[] row = {Constants.NONE, services.getUserService().getName(booking.getStudentId()),
                services.getBookingService().getClassTitle(booking.getId()),
                MoneyUtil.formatMoney(classSession.getFee()), Constants.NONE, DateUtil.formatDate(date),
                Constants.STATUS_UNPAID};
            if (booking.matches(keyword) || rowContains(row, keyword)) {
                rows.add(row);
            }
        }
    }

    // Looks up the student's name and the class title for one payment
    private String[] toRow(Payment payment) throws SdamsException {
        String classTitle = services.getBookingService().getClassTitle(payment.getBookingId());
        return new String[] {payment.getId(), services.getUserService().getName(payment.getStudentId()),
            classTitle, MoneyUtil.formatMoney(payment.getAmount()), payment.getMethod().getDisplayName(),
            DateUtil.formatDate(payment.getPaymentDate()), payment.getStatus().name()};
    }
}
