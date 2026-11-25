package sdams.view.admin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.model.enums.PaymentStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.util.Validator;
import sdams.view.common.BaseTablePanel;

/**
 * Administrator: view and filter past payments made by students.
 *
 * @author Player H
 */
public class PaymentRecordsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Payment ID", "Student", "Class", "Amount", "Method", "Date", "Status"
    };
    private static final String ALL = "All";
    private static final int DATE_COLUMNS = 8;

    private final AppServices services;
    private final JTextField fromField = new JTextField(DATE_COLUMNS);
    private final JTextField toField = new JTextField(DATE_COLUMNS);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[] {
        ALL, PaymentStatus.PAID.name(), PaymentStatus.REFUNDED.name()
    });

    /** Builds the screen. It has no buttons: payment records are read-only here. */
    public PaymentRecordsPanel(AppServices services) {
        super("Payment Records", "View and filter past payments made by students.", COLUMNS, "records");
        this.services = services;
        fromField.setToolTipText("dd/mm/yyyy, then press Enter");
        toField.setToolTipText("dd/mm/yyyy, then press Enter");
        addFilter(Constants.FIELD_FROM, fromField);
        addFilter(Constants.FIELD_TO, toField);
        addFilter("Status", statusFilter);
        // Dates apply on Enter, so half-typed dates don't show errors
        fromField.addActionListener(e -> refresh());
        toField.addActionListener(e -> refresh());
        statusFilter.addActionListener(e -> refresh());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        LocalDate from = Validator.optionalDate(Constants.FIELD_FROM, fromField.getText());
        LocalDate to = Validator.optionalDate(Constants.FIELD_TO, toField.getText());
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException(Constants.FIELD_TO, Constants.MSG_DATE_RANGE);
        }
        List<String[]> rows = new ArrayList<>();
        for (Payment payment : services.getPaymentService().filter(from, to, getSelectedStatus())) {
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

    // "All" means no status filter
    private PaymentStatus getSelectedStatus() {
        String selected = (String) statusFilter.getSelectedItem();
        if (ALL.equals(selected)) {
            return null;
        }
        return PaymentStatus.valueOf(selected);
    }

    @Override
    protected void clearFilters() {
        fromField.setText("");
        toField.setText("");
        statusFilter.setSelectedIndex(0);
    }
}
