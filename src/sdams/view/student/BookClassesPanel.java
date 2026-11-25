package sdams.view.student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.enums.Discipline;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.DateField;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Student: browse upcoming classes and book one.
 *
 * @author Player C
 */
public class BookClassesPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Class ID", "Class", "Discipline", "Instructor", "Date", "Time", "Seats", "Fee"
    };

    private final AppServices services;
    private final String studentId;
    private final JComboBox<String> disciplineFilter = addComboFilter(Constants.FIELD_DISCIPLINE,
            Discipline.values());
    private final DateField dateField = addDateFilter(Constants.FIELD_DATE);

    /** Builds the screen for one student. */
    public BookClassesPanel(AppServices services, String studentId) {
        super("Book Classes", "Select an open class and press Book.", COLUMNS, "classes");
        this.services = services;
        this.studentId = studentId;
        addButton(Theme.primaryButton("Book selected class")).addActionListener(e -> bookClass());
    }

    // Full classes are listed too, so the student sees why they can't book them
    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        LocalDate date = dateField.getDate();
        List<String[]> rows = new ArrayList<>();
        for (ClassSession classSession : services.getClassService().getUpcomingClasses()) {
            boolean dateMatches = date == null || classSession.getDate().equals(date);
            if (!dateMatches || !comboMatches(disciplineFilter, classSession.getDiscipline())) {
                continue;
            }
            String[] row = toRow(classSession);
            if (rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private String[] toRow(ClassSession classSession) throws SdamsException {
        int booked = services.getBookingService().countActiveBookings(classSession.getId());
        return new String[] {classSession.getId(), classSession.getTitle(),
            classSession.getDiscipline().getDisplayName(),
            services.getUserService().getName(classSession.getInstructorId()),
            DateUtil.formatDate(classSession.getDate()), classSession.getTimeText(),
            classSession.getSeatsText(booked), MoneyUtil.formatMoney(classSession.getFee())};
    }

    private void bookClass() {
        String classId = getSelectedId();
        if (classId == null) {
            return;
        }
        try {
            services.getBookingService().bookClass(studentId, classId);
            refresh();
            UiHelper.showInfo(this, Constants.MSG_BOOKED);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
