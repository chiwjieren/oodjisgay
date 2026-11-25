package sdams.view.facilities;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.FacilityProblem;
import sdams.model.enums.ProblemStatus;
import sdams.service.FacilityProblemService;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseFormDialog;

/**
 * Facilities Officer: change a problem's status, who it is assigned to and the remarks.
 *
 * @author Player J
 */
public class ProblemUpdateDialog extends BaseFormDialog { // OOP: inheritance

    private static final int TEXT_ROWS = 4;
    private static final int TEXT_COLUMNS = 24;

    private final FacilityProblemService problemService;
    private final FacilityProblem problem;
    private final String reporterName;
    private final JComboBox<ProblemStatus> statusBox = new JComboBox<>(ProblemStatus.values());
    private final JTextField assignedField = new JTextField();
    private final JTextArea remarksArea = new JTextArea(TEXT_ROWS, TEXT_COLUMNS);

    /** Opens for one problem. reporterName is the instructor who reported it. */
    public ProblemUpdateDialog(Component parent, FacilityProblemService problemService, FacilityProblem problem,
            String reporterName) {
        super(parent, "Update Problem");
        this.problemService = problemService;
        this.problem = problem;
        this.reporterName = reporterName;
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_PROBLEM, new JScrollPane(buildSummary()));
        addField(Constants.FIELD_REMARKS, new JScrollPane(remarksArea));
        addField(Constants.FIELD_STATUS, statusBox);
        addField(Constants.FIELD_ASSIGNED_TO, assignedField);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        statusBox.setSelectedItem(problem.getStatus());
        assignedField.setText(problem.getAssignedTo());
        remarksArea.setText(problem.getRemarks());
    }

    // Read-only box with what the instructor reported
    private JTextArea buildSummary() {
        JTextArea summary = new JTextArea(TEXT_ROWS, TEXT_COLUMNS);
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setText(problem.getId() + " - " + problem.getCategory().getDisplayName() + " - "
                + problem.getLocation() + "\nReported by " + reporterName + " on "
                + DateUtil.formatDate(problem.getReportDate()) + "\n" + problem.getDescription());
        return summary;
    }

    @Override
    protected void onSave() throws SdamsException {
        // A new line would break the one-record-per-line file, so it becomes a space
        String remarks = remarksArea.getText().replace('\n', ' ');
        problemService.updateByOfficer(problem.getId(), (ProblemStatus) statusBox.getSelectedItem(),
                assignedField.getText(), remarks);
    }
}
