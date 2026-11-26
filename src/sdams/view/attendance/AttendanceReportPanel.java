package sdams.view.attendance;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import sdams.exception.SdamsException;
import sdams.model.AttendanceSummary;
import sdams.service.AttendanceService;
import sdams.util.Constants;
import sdams.util.CsvExporter;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.SummaryCard;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Attendance Officer: totals attended, absent and late, by student or by class.
 *
 * @author Player C
 */
public class AttendanceReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Student / class", "Attended", "Absent", "Late"};
    private static final String BY_STUDENT = "Student";
    private static final String BY_CLASS = "Class";
    private static final String FILE_PREFIX = "attendance-by-";

    private final AttendanceService attendanceService;
    private final JComboBox<String> groupBox = new JComboBox<>(new String[] {BY_STUDENT, BY_CLASS});
    private final SummaryCard attendedCard = new SummaryCard("Total attended (present + late)");
    private final SummaryCard absentCard = new SummaryCard("Total absent");
    private final SummaryCard lateCard = new SummaryCard("Total late");
    private final List<AttendanceSummary> shownSummaries = new ArrayList<>(); // what the table shows now

    /** Builds the report screen with its Export button. */
    public AttendanceReportPanel(AttendanceService attendanceService) {
        super("Attendance Report", "Totals attended, absent and late.", COLUMNS, "rows");
        this.attendanceService = attendanceService;
        addFilter(Constants.FIELD_SUMMARISE_BY, groupBox);
        groupBox.addActionListener(e -> reloadTable());
        addSummaryCard(attendedCard);
        addSummaryCard(absentCard);
        addSummaryCard(lateCard);
        addButton(Theme.primaryButton("Export to Excel")).addActionListener(e -> exportCsv());
    }

    // The cards add up the rows that are shown, so they follow the search
    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        int attended = 0;
        int absent = 0;
        int late = 0;
        List<String[]> rows = new ArrayList<>();
        shownSummaries.clear();
        for (AttendanceSummary summary : loadSummaries()) {
            if (summary.getName().toLowerCase().contains(keyword)) {
                shownSummaries.add(summary);
                rows.add(summary.toReportRow()); // the table and the CSV show the same values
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

    // EXTRA: attendance report CSV export - saves exactly the rows on screen
    private void exportCsv() {
        if (shownSummaries.isEmpty()) {
            UiHelper.showError(this, Constants.MSG_NOTHING_TO_EXPORT);
            return;
        }
        String groupName = ((String) groupBox.getSelectedItem()).toLowerCase();
        JFileChooser chooser = new JFileChooser(new File(Constants.EXPORTS_FOLDER));
        chooser.setSelectedFile(new File(Constants.EXPORTS_FOLDER, FILE_PREFIX + groupName + Constants.CSV_EXTENSION));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return; // the user pressed Cancel
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(Constants.CSV_EXTENSION)) {
            file = new File(file.getPath() + Constants.CSV_EXTENSION);
        }
        try {
            CsvExporter.export(file.toPath(), COLUMNS, shownSummaries);
            UiHelper.showInfo(this, String.format(Constants.MSG_EXPORTED, file.getAbsolutePath()));
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    @Override
    protected void clearFilters() {
        groupBox.setSelectedIndex(0);
    }
}
