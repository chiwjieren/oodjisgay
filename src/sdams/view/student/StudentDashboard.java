package sdams.view.student;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;
import sdams.util.DateUtil;
import sdams.view.common.DashboardPanel;
import sdams.view.common.SummaryCard;

/**
 * Student home screen: upcoming bookings, unpaid bookings and classes attended.
 *
 * @author Player C
 */
public class StudentDashboard extends DashboardPanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Class", "Instructor", "Date", "Time", "Status"};

    private final AppServices services;
    private final String studentId;
    private final SummaryCard upcomingCard = addCard("Upcoming classes");
    private final SummaryCard unpaidCard = addCard("Unpaid bookings");
    private final SummaryCard attendedCard = addCard("Classes attended");

    /** Builds the dashboard for one student. */
    public StudentDashboard(AppServices services, String studentId) {
        super("Upcoming classes", COLUMNS);
        this.services = services;
        this.studentId = studentId;
        addQuickAction(MenuItem.BOOK_CLASSES);
        addQuickAction(MenuItem.PAYMENTS);
        addQuickAction(MenuItem.RATE_INSTRUCTOR);
    }

    // The table lists active bookings whose class hasn't started yet
    @Override
    protected List<String[]> loadSummary() throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        int attended = 0;
        for (Booking booking : services.getBookingService().getByStudent(studentId)) {
            ClassSession classSession = services.getClassService().findOrNull(booking.getClassId());
            if (classSession == null) {
                continue; // class line missing or unreadable
            }
            if (booking.isBooked() && !classSession.isPast()) {
                rows.add(new String[] {classSession.getTitle(),
                    services.getUserService().getName(classSession.getInstructorId()),
                    DateUtil.formatDate(classSession.getDate()), classSession.getTimeText(),
                    booking.getStatus().name()});
            }
            // Only active bookings, so a class that was cancelled and booked again counts once
            boolean attendedClass = services.getAttendanceService().hasAttended(studentId, classSession.getId());
            if (booking.isBooked() && attendedClass) {
                attended++;
            }
        }
        upcomingCard.setValue(String.valueOf(rows.size()));
        unpaidCard.setValue(String.valueOf(services.getBookingService().getUnpaidBookings(studentId).size()));
        attendedCard.setValue(String.valueOf(attended));
        return rows;
    }
}
