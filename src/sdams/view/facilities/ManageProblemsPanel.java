package sdams.view.facilities;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.FacilityProblem;
import sdams.model.enums.ProblemStatus;
import sdams.service.AppServices;
import sdams.service.FacilityProblemService;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Facilities Officer: view, search and update problems reported by instructors.
 *
 * @author Player J
 */
public class ManageProblemsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Problem ID", "Reported by", "Category", "Location", "Reported on", "Status", "Assigned to"
    };

    private final AppServices services;
    private final JComboBox<String> statusFilter = addComboFilter(Constants.FIELD_STATUS, ProblemStatus.values());

    /** Builds the screen. */
    public ManageProblemsPanel(AppServices services) {
        super("Facility Problems", "View, search and update problems reported by instructors.", COLUMNS,
                "problems");
        this.services = services;
        addButton(Theme.primaryButton("Update selected problem")).addActionListener(e -> updateProblem());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (FacilityProblem problem : services.getFacilityProblemService().getAll()) {
            if (!comboMatches(statusFilter, problem.getStatus())) {
                continue;
            }
            String[] row = {problem.getId(), services.getUserService().getName(problem.getReportedBy()),
                problem.getCategory().getDisplayName(), problem.getLocation(),
                DateUtil.formatDate(problem.getReportDate()), problem.getStatus().name(), problem.getAssignedTo()};
            if (problem.matches(keyword) || rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private void updateProblem() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            FacilityProblemService problemService = services.getFacilityProblemService();
            FacilityProblem problem = problemService.findById(id);
            String reporterName = services.getUserService().getName(problem.getReportedBy());
            if (new ProblemUpdateDialog(this, problemService, problem, reporterName).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
