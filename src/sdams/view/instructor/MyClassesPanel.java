package sdams.view.instructor;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.enums.ClassStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Instructor: add, view, search, update and cancel their own classes.
 *
 * @author Player J
 */
public class MyClassesPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Class ID", "Title", "Discipline", "Date", "Time", "Room", "Seats", "Status"
    };

    private final AppServices services;
    private final String instructorId;
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, ClassStatus.values());

    /** Builds the screen for one instructor. */
    public MyClassesPanel(AppServices services, String instructorId) {
        super("My Classes", COLUMNS, "classes");
        this.services = services;
        this.instructorId = instructorId;
        addButton(Theme.primaryButton("Add class")).addActionListener(e -> addClass());
        addButton(Theme.plainButton(Constants.BUTTON_EDIT)).addActionListener(e -> editClass());
        addButton(Theme.dangerButton("Cancel class")).addActionListener(e -> cancelClass());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (ClassSession classSession : services.getClassService().getByInstructor(instructorId)) {
            if (classSession.matches(keyword) && comboMatches(statusFilter, classSession.getStatus())) {
                int booked = services.getBookingService().countActiveBookings(classSession.getId());
                rows.add(new String[] {classSession.getId(), classSession.getTitle().getDisplayName(),
                    classSession.getDiscipline().getDisplayName(), DateUtil.formatDate(classSession.getDate()),
                    classSession.getTimeText(), classSession.getRoom().getDisplayName(),
                    classSession.getSeatsText(booked), classSession.getStatus().name()});
            }
        }
        return rows;
    }

    private void addClass() {
        if (new ClassFormDialog(this, services, instructorId, null, 0).open()) {
            refresh();
        }
    }

    private void editClass() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            // Refuses straight away if the class is cancelled or completed
            ClassSession classSession = services.getClassService().findChangeableClass(id, instructorId);
            int bookedSeats = services.getBookingService().countActiveBookings(id);
            if (new ClassFormDialog(this, services, instructorId, classSession, bookedSeats).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    // Cancelling also cancels the bookings and refunds paid ones (see BookingService)
    private void cancelClass() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            // Say why first, instead of asking to cancel a class that can't be cancelled
            services.getClassService().findChangeableClass(id, instructorId);
            if (!UiHelper.confirm(this, Constants.MSG_CONFIRM_CANCEL_CLASS)) {
                return;
            }
            services.getBookingService().cancelClass(id, instructorId);
            refresh();
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
