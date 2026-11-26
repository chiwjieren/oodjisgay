package sdams.view.attendance;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.enums.AttendanceStatus;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;
import sdams.util.DateUtil;
import sdams.view.common.DashboardPanel;
import sdams.view.common.SummaryCard;

/**
 * Attendance Officer home screen: today's classes, classes still to mark, records taken and late count.
 *
 * @author Player C
 */
public class AttendanceDashboard extends DashboardPanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Class", "Instructor", "Date", "Students not marked"};

    private final AppServices services;
    private final SummaryCard todayCard = addCard("Today's classes");
    private final SummaryCard toMarkCard = addCard("Classes to mark");
    private final SummaryCard recordsCard = addCard("Records taken");
    private final SummaryCard lateCard = addCard("Late");

    /** Builds the dashboard. */
    public AttendanceDashboard(AppServices services) {
        super("Classes awaiting attendance", COLUMNS);
        this.services = services;
        addQuickAction(MenuItem.TAKE_ATTENDANCE);
        addQuickAction(MenuItem.ATTENDANCE_RECORDS);
        addQuickAction(MenuItem.ATTENDANCE_REPORT);
    }

    @Override
    protected List<String[]> loadSummary() throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (ClassSession classSession : services.getClassService().getClassesForAttendance()) {
            int notMarked = countNotMarked(classSession);
            if (notMarked > 0) {
                rows.add(new String[] {classSession.getTitle(),
                    services.getUserService().getName(classSession.getInstructorId()),
                    DateUtil.formatDate(classSession.getDate()), String.valueOf(notMarked)});
            }
        }
        List<AttendanceRecord> records = services.getAttendanceService().getAll();
        int late = 0;
        for (AttendanceRecord record : records) {
            if (record.getStatus() == AttendanceStatus.LATE) {
                late++;
            }
        }
        todayCard.setValue(String.valueOf(countTodaysClasses()));
        toMarkCard.setValue(String.valueOf(rows.size()));
        recordsCard.setValue(String.valueOf(records.size()));
        lateCard.setValue(String.valueOf(late));
        return rows;
    }

    // Classes dated today that weren't cancelled
    private int countTodaysClasses() throws SdamsException {
        int count = 0;
        for (ClassSession classSession : services.getClassService().getAll()) {
            if (classSession.getDate().equals(LocalDate.now()) && classSession.getStatus() != ClassStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    // Booked students of the class who have no attendance record yet
    private int countNotMarked(ClassSession classSession) throws SdamsException {
        int count = 0;
        for (Booking booking : services.getBookingService().getActiveByClass(classSession.getId())) {
            if (services.getAttendanceService().findByBooking(booking.getId()) == null) {
                count++;
            }
        }
        return count;
    }
}
