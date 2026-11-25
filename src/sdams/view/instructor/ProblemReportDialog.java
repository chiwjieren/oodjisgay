package sdams.view.instructor;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.FacilityProblem;
import sdams.model.enums.ProblemCategory;
import sdams.service.FacilityProblemService;
import sdams.util.Constants;
import sdams.view.common.BaseFormDialog;

/**
 * Instructor: report a facility problem, or edit one that is still REPORTED.
 *
 * @author Player J
 */
public class ProblemReportDialog extends BaseFormDialog { // OOP: inheritance

    private static final int DESCRIPTION_ROWS = 4;

    private final FacilityProblemService problemService;
    private final String instructorId;
    private final FacilityProblem existingProblem; // null when reporting a new one
    private final JComboBox<ProblemCategory> categoryBox = new JComboBox<>(ProblemCategory.values());
    private final JTextField locationField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(DESCRIPTION_ROWS, 0);

    /** existingProblem is null for a new report, or the problem to edit. */
    public ProblemReportDialog(Component parent, FacilityProblemService problemService, String instructorId,
            FacilityProblem existingProblem) {
        super(parent, existingProblem == null ? "Report Facility Problem" : "Edit Facility Problem");
        this.problemService = problemService;
        this.instructorId = instructorId;
        this.existingProblem = existingProblem;
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_CATEGORY, categoryBox);
        addField(Constants.FIELD_LOCATION, locationField);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        addField(Constants.FIELD_DESCRIPTION, new JScrollPane(descriptionArea));
        if (existingProblem != null) {
            categoryBox.setSelectedItem(existingProblem.getCategory());
            locationField.setText(existingProblem.getLocation());
            descriptionArea.setText(existingProblem.getDescription());
        }
    }

    @Override
    protected void onSave() throws SdamsException {
        ProblemCategory category = (ProblemCategory) categoryBox.getSelectedItem();
        // A new line would break the one-record-per-line file, so it becomes a space
        String description = descriptionArea.getText().replace('\n', ' ');
        if (existingProblem == null) {
            problemService.reportProblem(instructorId, category, description, locationField.getText());
        } else {
            problemService.updateByInstructor(existingProblem.getId(), instructorId, category, description,
                    locationField.getText());
        }
    }
}
