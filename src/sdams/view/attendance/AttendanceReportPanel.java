package sdams.view.attendance;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.AttendanceSummary;
import sdams.service.AttendanceService;
import sdams.util.Constants;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.SummaryCard;

/**
 * Attendance Officer: totals attended, absent and late, by student or by class.
 *
 * @author Player C
 */
public class AttendanceReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Student / class", "Attended", "Absent", "Late"};
    private static final String BY_STUDENT = "Student";
    private static final String BY_CLASS = "Class";

    private final AttendanceService attendanceService;
    private final JComboBox<String> groupBox = new JComboBox<>(new String[] {BY_STUDENT, BY_CLASS});
    private final SummaryCard attendedCard = new SummaryCard("Total attended (present + late)");
    private final SummaryCard absentCard = new SummaryCard("Total absent");
    private final SummaryCard lateCard = new SummaryCard("Total late");

    /** Builds the report screen. It is read-only, so it has no buttons yet. */
    public AttendanceReportPanel(AttendanceService attendanceService) {
        super("Attendance Report", "Totals attended, absent and late.", COLUMNS, "rows");
        this.attendanceService = attendanceService;
        addFilter(Constants.FIELD_SUMMARISE_BY, groupBox);
        groupBox.addActionListener(e -> reloadTable());
        addSummaryCard(attendedCard);
        addSummaryCard(absentCard);
        addSummaryCard(lateCard);
    }

    // The cards add up the rows that are shown, so they follow the search
    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        int attended = 0;
        int absent = 0;
        int late = 0;
        List<String[]> rows = new ArrayList<>();
        for (AttendanceSummary summary : loadSummaries()) {
            if (summary.getName().toLowerCase().contains(keyword)) {
                rows.add(new String[] {summary.getName(), String.valueOf(summary.getAttended()),
                    String.valueOf(summary.getAbsent()), String.valueOf(summary.getLate())});
                attended += summary.getAttended();
                absent += summary.getAbsent();
                late += summary.getLate();
            }
        }
        attendedCard.setValue(String.valueOf(attended));
        absentCard.setValue(String.valueOf(absent));
        lateCard.setValue(String.valueOf(late));
        return rows;
    }

    private List<AttendanceSummary> loadSummaries() throws SdamsException {
        if (BY_CLASS.equals(groupBox.getSelectedItem())) {
            return attendanceService.getTotalsByClass();
        }
        return attendanceService.getTotalsByStudent();
    }

    @Override
    protected void clearFilters() {
        groupBox.setSelectedIndex(0);
    }
}
