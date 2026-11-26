package sdams.view.manager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.RevenueRow;
import sdams.model.enums.MenuItem;
import sdams.model.enums.Role;
import sdams.service.AppServices;
import sdams.service.UserService;
import sdams.util.MoneyUtil;
import sdams.view.common.DashboardPanel;
import sdams.view.common.SummaryCard;

/**
 * Manager home screen: this month's revenue and registrations, and active admins and staff.
 *
 * @author Player H
 */
public class ManagerDashboard extends DashboardPanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Class", "Registrations", "Revenue", "Period"};

    private final AppServices services;
    private final SummaryCard revenueCard = addCard("Revenue this month");
    private final SummaryCard registrationsCard = addCard("Registrations this month");
    private final SummaryCard adminsCard = addCard("Active administrators");
    private final SummaryCard staffCard = addCard("Active staff");

    /** Builds the dashboard. */
    public ManagerDashboard(AppServices services) {
        super("Revenue this month", COLUMNS);
        this.services = services;
        addQuickAction(MenuItem.ADMINISTRATORS);
        addQuickAction(MenuItem.REVENUE_REPORT);
    }

    @Override
    protected List<String[]> loadSummary() throws SdamsException {
        LocalDate today = LocalDate.now();
        int registrations = 0;
        double revenue = 0;
        List<String[]> rows = new ArrayList<>();
        for (RevenueRow row : services.getReportService().getRevenue(today.getYear(), today.getMonthValue())) {
            registrations += row.getRegistrations();
            revenue += row.getRevenue();
            rows.add(new String[] {row.getClassTitle(), String.valueOf(row.getRegistrations()),
                MoneyUtil.formatMoney(row.getRevenue()), row.getPeriod()});
        }
        revenueCard.setValue(MoneyUtil.formatMoney(revenue));
        registrationsCard.setValue(String.valueOf(registrations));
        UserService userService = services.getUserService();
        adminsCard.setValue(String.valueOf(userService.countActive(userService.getByRole(Role.ADMIN))));
        staffCard.setValue(String.valueOf(userService.countActive(userService.getStaff())));
        return rows;
    }
}
