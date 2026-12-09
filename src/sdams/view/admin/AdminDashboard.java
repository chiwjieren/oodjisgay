package sdams.view.admin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Payment;
import sdams.model.enums.Role;
import sdams.service.AppServices;
import sdams.service.UserService;
import sdams.util.MoneyUtil;
import sdams.view.common.DashboardPanel;
import sdams.view.common.SummaryCard;

/**
 * Administrator home screen: active staff and students, and payments this month.
 *
 * @author Player H
 */
public class AdminDashboard extends DashboardPanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Payment ID", "Student", "Class", "Amount", "Method", "Status"};
    private static final int RECENT_COUNT = 5;

    private final AppServices services;
    private final SummaryCard staffCard = addCard("Active staff");
    private final SummaryCard studentsCard = addCard("Active students");
    private final SummaryCard paymentsCard = addCard("Payment records this month");
    private final SummaryCard unpaidCard = addCard("Unpaid bookings");

    /** Builds the dashboard. */
    public AdminDashboard(AppServices services) {
        super("Recent payments", COLUMNS);
        this.services = services;
    }

    @Override
    protected List<String[]> loadSummary() throws SdamsException {
        UserService userService = services.getUserService();
        staffCard.setValue(String.valueOf(userService.countActive(userService.getStaff())));
        studentsCard.setValue(String.valueOf(userService.countActive(userService.getByRole(Role.STUDENT))));
        LocalDate today = LocalDate.now();
        List<Payment> thisMonth = services.getPaymentService().filterByDate(today.withDayOfMonth(1), today);
        paymentsCard.setValue(String.valueOf(thisMonth.size()));
        unpaidCard.setValue(String.valueOf(services.getBookingService().getAllUnpaidBookings().size()));

        // New payments are added at the end of the file, so the last ones are the most recent
        List<Payment> payments = services.getPaymentService().getAll();
        List<String[]> rows = new ArrayList<>();
        for (int i = payments.size() - 1; i >= 0 && rows.size() < RECENT_COUNT; i--) {
            rows.add(toRow(payments.get(i)));
        }
        return rows;
    }

    private String[] toRow(Payment payment) throws SdamsException {
        return new String[] {payment.getId(), services.getUserService().getName(payment.getStudentId()),
            services.getBookingService().getClassTitle(payment.getBookingId()),
            MoneyUtil.formatMoney(payment.getAmount()), payment.getMethod().getDisplayName(),
            payment.getStatus().name()};
    }
}
