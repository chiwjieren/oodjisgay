package sdams.view.attendance;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.ClassSession;
import sdams.model.enums.Discipline;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.Validator;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Attendance Officer: search records by student, class, instructor, discipline and date.
 *
 * @author Player C
 */
public class AttendanceRecordsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Record ID", "Student", "Class", "Instructor", "Discipline", "Date", "Status"
    };
    private static final int DATE_COLUMNS = 8;

    private final AppServices services;
    private final String officerId;
    private final JComboBox<String> disciplineFilter = addComboFilter(Constants.FIELD_DISCIPLINE,
            Discipline.values());
    private final JTextField dateField = new JTextField(DATE_COLUMNS);

    /** Builds the screen. The search box matches student, class and instructor names or IDs. */
    public AttendanceRecordsPanel(AppServices services, String officerId) {
        super("Attendance Records", "Search records by student, class, instructor, discipline and date.",
                COLUMNS, "records");
        this.services = services;
        this.officerId = officerId;
        dateField.setToolTipText("Class date dd/mm/yyyy, then press Enter");
        addFilter(Constants.FIELD_DATE, dateField);
        dateField.addActionListener(e -> reloadTable());
        addButton(Theme.plainButton("Edit selected")).addActionListener(e -> editRecord());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        LocalDate date = Validator.optionalDate(Constants.FIELD_DATE, dateField.getText());
        List<String[]> rows = new ArrayList<>();
        for (AttendanceRecord record : services.getAttendanceService().getAll()) {
            ClassSession classSession = services.getClassService().findById(record.getClassId());
            boolean dateMatches = date == null || classSession.getDate().equals(date);
            if (!dateMatches || !comboMatches(disciplineFilter, classSession.getDiscipline())) {
                continue;
            }
            String[] row = {record.getId(), services.getUserService().getName(record.getStudentId()),
                classSession.getTitle(), services.getUserService().getName(classSession.getInstructorId()),
                classSession.getDiscipline().getDisplayName(), DateUtil.formatDate(classSession.getDate()),
                record.getStatus().name()};
            // Also match IDs, e.g. U008 or CL001
            if (record.matches(keyword) || rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private void editRecord() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            AttendanceRecord record = services.getAttendanceService().findById(id);
            String studentName = services.getUserService().getName(record.getStudentId());
            String classTitle = services.getClassService().getTitle(record.getClassId());
            if (new AttendanceEditDialog(this, services, record, officerId, studentName, classTitle).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    @Override
    protected void clearFilters() {
        dateField.setText("");
    }
}
