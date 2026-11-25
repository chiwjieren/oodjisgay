package sdams.view.manager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.SummaryCard;

/**
 * Manager: all staff with a total for each role, filtered by role and name.
 *
 * @author Player H
 */
public class StaffReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Staff ID", "Full name", "Role", "Email", "Phone", "Status"};
    private static final Role[] REPORT_ROLES = {Role.ADMIN, Role.INSTRUCTOR, Role.FACILITIES, Role.ATTENDANCE};
    private static final String[] CARD_LABELS = {
        "Administrators", "Instructors", "Facilities officers", "Attendance officers"
    };

    private final AppServices services;
    private final JComboBox<String> roleFilter = addComboFilter(Constants.FIELD_ROLE, REPORT_ROLES);
    private final SummaryCard[] cards = new SummaryCard[REPORT_ROLES.length]; // same order as REPORT_ROLES

    /** Builds the report. It is read-only, so it has no buttons. */
    public StaffReportPanel(AppServices services) {
        super("Staff Report", "Administrators, instructors, facilities officers and attendance officers. "
                + "Search by name.", COLUMNS, "staff");
        this.services = services;
        for (int i = 0; i < cards.length; i++) {
            cards[i] = new SummaryCard(CARD_LABELS[i]);
            addSummaryCard(cards[i]);
        }
    }

    // The cards count the rows that are shown, so they follow the filters
    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<User> shown = new ArrayList<>();
        List<String[]> rows = new ArrayList<>();
        for (User user : loadStaff()) {
            if (comboMatches(roleFilter, user.getRole()) && user.getFullName().toLowerCase().contains(keyword)) {
                shown.add(user);
                rows.add(new String[] {user.getId(), user.getFullName(), user.getRole().getDisplayName(),
                    user.getEmail(), user.getPhone(), user.getStatus().getDisplayName()});
            }
        }
        showTotals(services.getReportService().getStaffTotals(shown));
        return rows;
    }

    // Administrators first, then the staff they manage
    private List<User> loadStaff() throws SdamsException {
        List<User> staff = services.getUserService().getByRole(Role.ADMIN);
        staff.addAll(services.getUserService().getStaff());
        return staff;
    }

    private void showTotals(Map<Role, Integer> totals) {
        for (int i = 0; i < REPORT_ROLES.length; i++) {
            Integer total = totals.get(REPORT_ROLES[i]);
            if (total == null) {
                total = 0; // no rows of this role
            }
            cards[i].setValue(String.valueOf(total));
        }
    }
}
