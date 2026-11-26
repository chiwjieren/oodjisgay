package sdams.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.model.RevenueRow;
import sdams.model.User;
import sdams.model.enums.Role;

/**
 * Builds the Manager's staff report and revenue report. They are worked out from
 * the other files each time, so this service has no file of its own.
 *
 * @author Player H
 */
public class ReportService {

    private static final int WHOLE_YEAR = 0; // month value meaning "every month"
    private static final String MONTH_PERIOD_FORMAT = "%d-%02d"; // 2026-11: Excel won't turn it into a date

    // OOP: association - the reports read payments, bookings and classes
    private final PaymentService paymentService;
    private final BookingService bookingService;
    private final ClassService classService;

    /** Uses the services that own the data. */
    public ReportService(PaymentService paymentService, BookingService bookingService, ClassService classService) {
        this.paymentService = paymentService;
        this.bookingService = bookingService;
        this.classService = classService;
    }

    /** Counts the users of each role in the list. */
    public Map<Role, Integer> getStaffTotals(List<User> users) {
        Map<Role, Integer> totals = new EnumMap<>(Role.class); // OOP: collections - one counter per role
        for (User user : users) {
            Role role = user.getRole();
            if (totals.containsKey(role)) {
                totals.put(role, totals.get(role) + 1);
            } else {
                totals.put(role, 1);
            }
        }
        return totals;
    }

    // OOP: overloading - same report, yearly (one argument) or monthly (two arguments)
    /** Returns the revenue of each class for a whole year. */
    public List<RevenueRow> getRevenue(int year) throws SdamsException {
        return buildRevenue(year, WHOLE_YEAR, String.valueOf(year));
    }

    /** Returns the revenue of each class for one month (1 to 12) of a year. */
    public List<RevenueRow> getRevenue(int year, int month) throws SdamsException {
        return buildRevenue(year, month, String.format(MONTH_PERIOD_FORMAT, year, month));
    }

    // Groups the PAID payments of the period by class. Refunded payments are not revenue.
    private List<RevenueRow> buildRevenue(int year, int month, String period) throws SdamsException {
        Map<String, RevenueRow> rows = new LinkedHashMap<>();
        for (Payment payment : paymentService.getAll()) {
            if (!payment.isPaid() || !isInPeriod(payment.getPaymentDate(), year, month)) {
                continue;
            }
            Booking booking = bookingService.findOrNull(payment.getBookingId());
            if (booking == null) {
                continue; // a payment without its booking can't be linked to a class
            }
            String classId = booking.getClassId();
            if (!rows.containsKey(classId)) {
                rows.put(classId, new RevenueRow(period, classService.getTitle(classId)));
            }
            rows.get(classId).addPayment(payment.getAmount());
        }
        return new ArrayList<>(rows.values());
    }

    private boolean isInPeriod(LocalDate date, int year, int month) {
        if (date.getYear() != year) {
            return false;
        }
        return month == WHOLE_YEAR || date.getMonthValue() == month;
    }
}
