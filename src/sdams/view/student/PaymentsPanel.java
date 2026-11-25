package sdams.view.student;

import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Payment;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.util.Validator;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.ErrorLabels;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Student: pay for booked classes and view past payments.
 *
 * @author Player C
 */
public class PaymentsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Payment ID", "Class", "Amount", "Method", "Date", "Status"};
    private static final int DATE_COLUMNS = 8;

    private final AppServices services;
    private final String studentId;
    private final JTextField fromField = new JTextField(DATE_COLUMNS);
    private final JComboBox<String> statusFilter;
    // The combo shows the class; the list at the same index holds its booking
    private final List<Booking> unpaidBookings = new ArrayList<>();
    private final JComboBox<ClassSession> bookingBox = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JComboBox<PaymentMethod> methodBox = new JComboBox<>(PaymentMethod.values());
    private final ErrorLabels errorLabels = new ErrorLabels();

    /** Builds the payment form and the payment history for one student. */
    public PaymentsPanel(AppServices services, String studentId) {
        super("Payments", "Pay for booked classes and view past payments.", COLUMNS, "payments");
        this.services = services;
        this.studentId = studentId;
        fromField.setToolTipText("dd/mm/yyyy, then press Enter");
        addFilter(Constants.FIELD_FROM, fromField);
        fromField.addActionListener(e -> reloadTable());
        statusFilter = addComboFilter(Constants.FIELD_STATUS, PaymentStatus.values());
        addSidePanel(buildPayForm());
    }

    private JPanel buildPayForm() {
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, Theme.SMALL_GAP));
        addFormField(fields, Constants.FIELD_BOOKING_TO_PAY, bookingBox);
        amountField.setEditable(false); // the amount is the class fee
        addFormField(fields, Constants.FIELD_AMOUNT, amountField);
        addFormField(fields, Constants.FIELD_PAYMENT_METHOD, methodBox);
        bookingBox.addActionListener(e -> showAmount());
        JButton payButton = Theme.primaryButton("Pay now");
        payButton.addActionListener(e -> pay());
        return UiHelper.formCard("Make a payment", fields, payButton);
    }

    private void addFormField(JPanel fields, String label, JComponent field) {
        fields.add(UiHelper.fieldBlock(label, field, errorLabels.create(label)));
    }

    // OOP: overriding - also reloads the unpaid bookings in the form
    @Override
    public void refresh() {
        super.refresh();
        unpaidBookings.clear();
        bookingBox.removeAllItems();
        try {
            for (Booking booking : services.getBookingService().getUnpaidBookings(studentId)) {
                unpaidBookings.add(booking);
                bookingBox.addItem(services.getClassService().findById(booking.getClassId()));
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
        bookingBox.setSelectedIndex(-1);
        methodBox.setSelectedIndex(-1);
        errorLabels.clear();
    }

    private void showAmount() {
        ClassSession classSession = (ClassSession) bookingBox.getSelectedItem();
        if (classSession == null) {
            amountField.setText("");
        } else {
            amountField.setText(MoneyUtil.formatMoney(classSession.getFee()));
        }
    }

    private void pay() {
        errorLabels.clear();
        try {
            ClassSession classSession = (ClassSession) bookingBox.getSelectedItem();
            Validator.requireSelected(Constants.FIELD_BOOKING_TO_PAY, classSession);
            Booking booking = unpaidBookings.get(bookingBox.getSelectedIndex());
            services.getPaymentService().pay(booking, classSession.getFee(),
                    (PaymentMethod) methodBox.getSelectedItem());
            refresh();
            UiHelper.showInfo(this, Constants.MSG_PAID);
        } catch (ValidationException e) {
            errorLabels.show(this, e);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        LocalDate from = Validator.optionalDate(Constants.FIELD_FROM, fromField.getText());
        List<String[]> rows = new ArrayList<>();
        for (Payment payment : services.getPaymentService().getByStudent(studentId)) {
            boolean afterFrom = from == null || !payment.getPaymentDate().isBefore(from);
            if (!afterFrom || !comboMatches(statusFilter, payment.getStatus())) {
                continue;
            }
            Booking booking = services.getBookingService().findById(payment.getBookingId());
            String[] row = {payment.getId(), services.getClassService().getTitle(booking.getClassId()),
                MoneyUtil.formatMoney(payment.getAmount()), payment.getMethod().getDisplayName(),
                DateUtil.formatDate(payment.getPaymentDate()), payment.getStatus().name()};
            if (rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }

    @Override
    protected void clearFilters() {
        fromField.setText("");
    }
}
