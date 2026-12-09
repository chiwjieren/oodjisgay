package sdams.view.student;

import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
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
import sdams.util.Validator;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.DateField;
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

    private final AppServices services;
    private final String studentId;
    private final DateField fromField = addDateFilter(Constants.FIELD_FROM);
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, PaymentStatus.values());
    // The combo shows the class; the list at the same index holds its booking
    private final List<Booking> unpaidBookings = new ArrayList<>();
    private final JComboBox<ClassSession> bookingBox = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JComboBox<PaymentMethod> methodBox = new JComboBox<>(PaymentMethod.values());
    private final ErrorLabels errorLabels = new ErrorLabels();

    /** Builds the payment form and the payment history for one student. */
    public PaymentsPanel(AppServices services, String studentId) {
        super("Payments", COLUMNS, "payments");
        this.services = services;
        this.studentId = studentId;
        addSidePanel(buildPayForm());
    }

    private JPanel buildPayForm() {
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, Theme.SMALL_GAP));
        fields.add(errorLabels.fieldBlock(Constants.FIELD_BOOKING_TO_PAY, bookingBox));
        amountField.setEditable(false); // the amount is the class fee
        fields.add(errorLabels.fieldBlock(Constants.FIELD_AMOUNT, amountField));
        fields.add(errorLabels.fieldBlock(Constants.FIELD_PAYMENT_METHOD, methodBox));
        bookingBox.addActionListener(e -> showAmount());
        JButton payButton = Theme.primaryButton("Pay now");
        payButton.addActionListener(e -> pay());
        return UiHelper.formCard("Make a payment", fields, payButton);
    }

    // OOP: overriding - also reloads the unpaid bookings in the form
    @Override
    public void refresh() {
        super.refresh();
        unpaidBookings.clear();
        bookingBox.removeAllItems();
        try {
            for (Booking booking : services.getBookingService().getUnpaidBookings(studentId)) {
                ClassSession classSession = services.getClassService().findOrNull(booking.getClassId());
                if (classSession != null) { // without its class the fee is unknown, so it can't be paid
                    unpaidBookings.add(booking);
                    bookingBox.addItem(classSession);
                }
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
            PaymentMethod method = (PaymentMethod) methodBox.getSelectedItem();
            Validator.requireSelected(Constants.FIELD_PAYMENT_METHOD, method);
            // Show exactly what will be paid, so nobody pays by accident
            String question = String.format(Constants.MSG_CONFIRM_PAY, MoneyUtil.formatMoney(classSession.getFee()),
                    classSession, method.getDisplayName());
            if (!UiHelper.confirm(this, question)) {
                return;
            }
            Booking booking = unpaidBookings.get(bookingBox.getSelectedIndex());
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
        } catch (ValidationException e) {
            errorLabels.show(this, e);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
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
        for (Payment payment : services.getPaymentService().getByStudent(studentId)) {
            boolean afterFrom = from == null || !payment.getPaymentDate().isBefore(from);
            if (!afterFrom || !comboMatches(statusFilter, payment.getStatus())) {
                continue;
            }
            String[] row = {payment.getId(), services.getBookingService().getClassTitle(payment.getBookingId()),
                MoneyUtil.formatMoney(payment.getAmount()), payment.getMethod().getDisplayName(),
                DateUtil.formatDate(payment.getPaymentDate()), payment.getStatus().name()};
            if (rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }
}
