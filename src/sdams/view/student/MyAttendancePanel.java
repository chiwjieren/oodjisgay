package sdams.view.student;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.AttendanceSummary;
import sdams.model.ClassSession;
import sdams.model.enums.AttendanceStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.SummaryCard;

/**
 * Student: their own attendance for every class, with totals.
 *
 * @author Player C
 */
public class MyAttendancePanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Class", "Instructor", "Discipline", "Date", "Status"};

    private final AppServices services;
    private final String studentId;
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS,
            AttendanceStatus.values());
    private final SummaryCard attendedCard = new SummaryCard("Attended");
    private final SummaryCard absentCard = new SummaryCard("Absent");
    private final SummaryCard lateCard = new SummaryCard("Late");
    private final SummaryCard percentCard = new SummaryCard("Attendance");

    /** Builds the screen for one student. Read-only, so it only has a Print button. */
    public MyAttendancePanel(AppServices services, String studentId) {
        super("My Attendance", COLUMNS, "records");
        this.services = services;
        this.studentId = studentId;
        addSummaryCard(attendedCard);
        addSummaryCard(absentCard);
        addSummaryCard(lateCard);
        addSummaryCard(percentCard);
        addPrintButton();
    }

    // The cards count every record; the filters only change the table
    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        AttendanceSummary totals = new AttendanceSummary(studentId, studentId); // reused from the attendance report
        List<String[]> rows = new ArrayList<>();
        for (AttendanceRecord record : services.getAttendanceService().getByStudent(studentId)) {
            totals.add(record.getStatus());
            ClassSession classSession = services.getClassService().findOrNull(record.getClassId());
            if (classSession == null) {
                continue; // its class line is missing or unreadable
            }
            String[] row = {classSession.getTitle().getDisplayName(),
                services.getUserService().getName(classSession.getInstructorId()),
                classSession.getDiscipline().getDisplayName(), DateUtil.formatDate(classSession.getDate()),
                record.getStatus().name()};
            if (comboMatches(statusFilter, record.getStatus()) && rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        attendedCard.setValue(String.valueOf(totals.getAttended()));
        absentCard.setValue(String.valueOf(totals.getAbsent()));
        lateCard.setValue(String.valueOf(totals.getLate()));
        percentCard.setValue(totals.getAttendancePercent() + Constants.PERCENT_SIGN);
        return rows;
    }
}
