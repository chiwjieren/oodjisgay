package sdams.view.facilities;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import sdams.exception.SdamsException;
import sdams.model.FacilityProblem;
import sdams.model.User;
import sdams.model.enums.ProblemStatus;
import sdams.model.enums.Role;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.Session;
import sdams.view.common.BaseFormDialog;
import sdams.view.common.UiHelper;

/**
 * Facilities Officer: change a problem's status, the officer it is assigned to and the remarks.
 *
 * @author Player J
 */
public class ProblemUpdateDialog extends BaseFormDialog { // OOP: inheritance

    private static final int TEXT_ROWS = 4;
    private static final int TEXT_COLUMNS = 24;

    private final AppServices services;
    private final FacilityProblem problem;
    private final JComboBox<ProblemStatus> statusBox = new JComboBox<>(ProblemStatus.values());
    private final JComboBox<User> officerBox = new JComboBox<>(); // shows names (User.toString)
    private final JTextArea remarksArea = new JTextArea(TEXT_ROWS, TEXT_COLUMNS);

    /** Opens for one problem. */
    public ProblemUpdateDialog(Component parent, AppServices services, FacilityProblem problem) {
        super(parent, "Update Problem");
        this.services = services;
        this.problem = problem;
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_PROBLEM, new JScrollPane(buildSummary()));
        addField(Constants.FIELD_REMARKS, new JScrollPane(remarksArea));
        addField(Constants.FIELD_STATUS, statusBox);
        addField(Constants.FIELD_ASSIGNED_TO, officerBox);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        statusBox.setSelectedItem(problem.getStatus());
        remarksArea.setText(problem.getRemarks());
        fillOfficers();
    }

    // Active facilities officers only; a new problem is assigned to whoever is logged in
    private void fillOfficers() {
        String assignedId = problem.getAssignedTo();
        if (assignedId.isEmpty()) {
            assignedId = Session.getCurrentUser().getId();
        }
        try {
            for (User officer : services.getUserService().getActiveByRole(Role.FACILITIES)) {
                officerBox.addItem(officer);
                if (officer.getId().equals(assignedId)) {
                    officerBox.setSelectedItem(officer);
                }
            }
        } catch (SdamsException e) {
            UiHelper.showError(null, e.getMessage()); // the list stays empty and Save asks to choose
        }
    }

    // Read-only box with what the instructor reported
    private JTextArea buildSummary() {
        JTextArea summary = new JTextArea(TEXT_ROWS, TEXT_COLUMNS);
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setText(problem.getId() + " - " + problem.getCategory().getDisplayName() + " - "
                + problem.getLocation().getDisplayName() + "\nReported by " + reporterName() + " on "
                + DateUtil.formatDate(problem.getReportDate()) + "\n" + problem.getDescription());
        return summary;
    }

    private String reporterName() {
        try {
            return services.getUserService().getName(problem.getReportedBy());
        } catch (SdamsException e) {
            return problem.getReportedBy(); // the ID still says who it was
        }
    }

    @Override
    protected void onSave() throws SdamsException {
        String officerId = null;
        User officer = (User) officerBox.getSelectedItem();
        if (officer != null) {
            officerId = officer.getId();
        }
        String remarks = remarksArea.getText(); // Validator turns line breaks into spaces
        services.getFacilityProblemService().updateByOfficer(problem.getId(),
                (ProblemStatus) statusBox.getSelectedItem(), officerId, remarks);
    }
}
