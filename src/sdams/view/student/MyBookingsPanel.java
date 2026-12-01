package sdams.view.student;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.enums.BookingStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Student: view, reschedule and cancel their bookings.
 *
 * @author Player C
 */
public class MyBookingsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Booking ID", "Class", "Instructor", "Date", "Time", "Status"};

    private final AppServices services;
    private final String studentId;
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, BookingStatus.values());

    /** Builds the screen for one student. */
    public MyBookingsPanel(AppServices services, String studentId) {
        super("My Bookings", COLUMNS, "bookings");
        this.services = services;
        this.studentId = studentId;
        addButton(Theme.primaryButton("Reschedule")).addActionListener(e -> reschedule());
        addButton(Theme.dangerButton("Cancel booking")).addActionListener(e -> cancelBooking());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (Booking booking : services.getBookingService().getByStudent(studentId)) {
            if (!comboMatches(statusFilter, booking.getStatus())) {
                continue;
            }
            String[] row = toRow(booking);
            if (rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private String[] toRow(Booking booking) throws SdamsException {
        ClassSession classSession = services.getClassService().findOrNull(booking.getClassId());
        if (classSession == null) {
            // The class line is missing or unreadable; still show the booking with its class ID
            return new String[] {booking.getId(), booking.getClassId(), "", "", "", booking.getStatus().name()};
        }
        return new String[] {booking.getId(), classSession.getTitle().getDisplayName(),
            services.getUserService().getName(classSession.getInstructorId()),
            DateUtil.formatDate(classSession.getDate()), classSession.getTimeText(), booking.getStatus().name()};
    }

    private void reschedule() {
        String bookingId = getSelectedId();
        if (bookingId == null) {
            return;
        }
        try {
            // Check first, so the student doesn't pick a new class for a booking that can't move
            Booking booking = services.getBookingService().findChangeableBooking(bookingId, studentId);
            ClassSession current = services.getClassService().findById(booking.getClassId());
            if (new RescheduleDialog(this, services, booking, current).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    // A paid booking is refunded (see BookingService.cancelBooking)
    private void cancelBooking() {
        String bookingId = getSelectedId();
        if (bookingId == null) {
            return;
        }
        try {
            // Say why first, instead of asking to cancel a booking that can't be cancelled
            services.getBookingService().findChangeableBooking(bookingId, studentId);
            if (!UiHelper.confirm(this, Constants.MSG_CONFIRM_CANCEL_BOOKING)) {
                return;
            }
            services.getBookingService().cancelBooking(bookingId, studentId);
            refresh();
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
