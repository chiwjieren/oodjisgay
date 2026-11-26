package sdams.view.attendance;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.AttendanceSummary;
import sdams.service.AttendanceService;
import sdams.util.Constants;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.CsvSaveDialog;
import sdams.view.common.SummaryCard;
import sdams.view.common.Theme;
import sdams.view.common.WarningRowRenderer;

/**
 * Attendance Officer: totals attended, absent and late, by student or by class.
 *
 * @author Player C
 */
public class AttendanceReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] CSV_HEADERS = {"Student / class", "Attended", "Absent", "Late", "Attendance"};
    private static final String[] COLUMNS = {"Student / class", "Attended", "Absent", "Late", "Attendance", "Warning"};
    private static final int WARNING_COLUMN = 5;
    private static final String LOW_ATTENDANCE = "Low attendance";
    private static final String NOT_APPLICABLE = "-";
    private static final String BY_STUDENT = "Student";
    private static final String BY_CLASS = "Class";
    private static final String FILE_PREFIX = "attendance-by-";

    private final AttendanceService attendanceService;
    private final JComboBox<String> groupBox = new JComboBox<>(new String[] {BY_STUDENT, BY_CLASS});
    private final SummaryCard attendedCard = new SummaryCard("Total attended");
    private final SummaryCard absentCard = new SummaryCard("Total absent");
    private final SummaryCard lateCard = new SummaryCard("Total late");
    private final SummaryCard lowCard = new SummaryCard("Students under " + Constants.LOW_ATTENDANCE_PERCENT + "%");
    private final List<AttendanceSummary> shownSummaries = new ArrayList<>(); // what the table shows now

    /** Builds the report screen with its Export button. */
    public AttendanceReportPanel(AttendanceService attendanceService) {
        super("Attendance Report", "Totals attended (present or late), absent and late.", COLUMNS, "rows");
        this.attendanceService = attendanceService;
        addFilter(Constants.FIELD_SUMMARISE_BY, groupBox);
        groupBox.addActionListener(e -> reloadTable());
        addSummaryCard(attendedCard);
        addSummaryCard(absentCard);
        addSummaryCard(lateCard);
        addSummaryCard(lowCard);
        setCellRenderer(new WarningRowRenderer(WARNING_COLUMN, LOW_ATTENDANCE)); // EXTRA: low attendance in red
        addButton(Theme.plainButton(Constants.BUTTON_EXPORT)).addActionListener(e -> exportCsv());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        shownSummaries.clear();
        for (AttendanceSummary summary : loadSummaries()) {
            if (summary.getName().toLowerCase().contains(keyword)) {
                shownSummaries.add(summary);
                rows.add(toRow(summary));
            }
        }
        showTotals();
        return rows;
    }

    // The CSV values plus a warning, which is only given per student
    private String[] toRow(AttendanceSummary summary) {
        String[] values = summary.toReportRow();
        String warning = "";
        if (isByStudent() && summary.isLowAttendance()) {
            warning = LOW_ATTENDANCE;
        }
        return new String[] {values[0], values[1], values[2], values[3], values[4], warning};
    }

    // The cards add up the rows that are shown, so they follow the search
    private void showTotals() {
        int attended = 0;
        int absent = 0;
        int late = 0;
        int lowStudents = 0;
        for (AttendanceSummary summary : shownSummaries) {
            attended += summary.getAttended();
            absent += summary.getAbsent();
            late += summary.getLate();
            if (summary.isLowAttendance()) {
                lowStudents++;
            }
        }
        attendedCard.setValue(String.valueOf(attended));
        absentCard.setValue(String.valueOf(absent));
        lateCard.setValue(String.valueOf(late));
        lowCard.setValue(isByStudent() ? String.valueOf(lowStudents) : NOT_APPLICABLE); // EXTRA: low-attendance count
    }

    private boolean isByStudent() {
        return BY_STUDENT.equals(groupBox.getSelectedItem());
    }

    private List<AttendanceSummary> loadSummaries() throws SdamsException {
        if (!isByStudent()) {
            return attendanceService.getTotalsByClass();
        }
        return attendanceService.getTotalsByStudent();
    }

    // EXTRA: attendance report CSV export - saves the same rows the table shows
    private void exportCsv() {
        String groupName = ((String) groupBox.getSelectedItem()).toLowerCase();
        CsvSaveDialog.save(this, FILE_PREFIX + groupName, CSV_HEADERS, shownSummaries);
    }

    @Override
    protected void clearFilters() {
        groupBox.setSelectedIndex(0);
    }
}
