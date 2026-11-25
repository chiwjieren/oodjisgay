package sdams.view.instructor;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.FacilityProblem;
import sdams.model.enums.ProblemStatus;
import sdams.service.FacilityProblemService;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Instructor: report facility problems and follow their status.
 *
 * @author Player J
 */
public class InstructorProblemsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Problem ID", "Category", "Location", "Reported on", "Status", "Remarks"
    };

    private final FacilityProblemService problemService;
    private final String instructorId;
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, ProblemStatus.values());

    /** Builds the screen for one instructor. */
    public InstructorProblemsPanel(FacilityProblemService problemService, String instructorId) {
        super("Facility Problems", "Report problems such as damaged mats, lighting or air-conditioning.",
                COLUMNS, "problems");
        this.problemService = problemService;
        this.instructorId = instructorId;
        addButton(Theme.primaryButton("Report problem")).addActionListener(e -> reportProblem());
        addButton(Theme.plainButton(Constants.BUTTON_EDIT_SELECTED)).addActionListener(e -> editProblem());
        addButton(Theme.dangerButton(Constants.BUTTON_DELETE_SELECTED)).addActionListener(e -> deleteProblem());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (FacilityProblem problem : problemService.getByReporter(instructorId)) {
            if (problem.matches(keyword) && comboMatches(statusFilter, problem.getStatus())) {
                rows.add(new String[] {problem.getId(), problem.getCategory().getDisplayName(),
                    problem.getLocation(), DateUtil.formatDate(problem.getReportDate()),
                    problem.getStatus().name(), problem.getRemarks()});
            }
        }
        return rows;
    }

    private void reportProblem() {
        if (new ProblemReportDialog(this, problemService, instructorId, null).open()) {
            refresh();
        }
    }

    private void editProblem() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            FacilityProblem problem = problemService.findById(id);
            // Check before opening, so the instructor doesn't type changes that can't be saved
            if (!problem.isEditableByInstructor()) {
                UiHelper.showError(this, Constants.MSG_PROBLEM_LOCKED);
                return;
            }
            if (new ProblemReportDialog(this, problemService, instructorId, problem).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    private void deleteProblem() {
        String id = getSelectedId();
        if (id == null || !UiHelper.confirm(this, Constants.MSG_CONFIRM_DELETE)) {
            return;
        }
        try {
            problemService.deleteByInstructor(id, instructorId);
            refresh();
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
