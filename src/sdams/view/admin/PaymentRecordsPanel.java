package sdams.view.admin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.model.enums.PaymentStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.DateField;

/**
 * Administrator: view and filter past payments made by students.
 *
 * @author Player H
 */
public class PaymentRecordsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Payment ID", "Student", "Class", "Amount", "Method", "Date", "Status"
    };
    private final AppServices services;
    private final DateField fromField = addDateFilter(Constants.FIELD_FROM);
    private final DateField toField = addDateFilter(Constants.FIELD_TO);
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, PaymentStatus.values());

    /** Builds the screen. It has no buttons: payment records are read-only here. */
    public PaymentRecordsPanel(AppServices services) {
        super("Payment Records", "View and filter past payments made by students.", COLUMNS, "records");
        this.services = services;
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
        return rows;
    }

    // Looks up the student's name and the class title for one payment
    private String[] toRow(Payment payment) throws SdamsException {
        String classTitle = "";
        Booking booking = services.getBookingService().findOrNull(payment.getBookingId());
        if (booking != null) {
            classTitle = services.getClassService().getTitle(booking.getClassId());
        }
        return new String[] {payment.getId(), services.getUserService().getName(payment.getStudentId()),
            classTitle, MoneyUtil.formatMoney(payment.getAmount()), payment.getMethod().getDisplayName(),
            DateUtil.formatDate(payment.getPaymentDate()), payment.getStatus().name()};
    }
}
