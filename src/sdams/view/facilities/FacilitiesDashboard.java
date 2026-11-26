package sdams.view.facilities;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Equipment;
import sdams.model.FacilityProblem;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;
import sdams.view.common.DashboardPanel;
import sdams.view.common.SummaryCard;

/**
 * Facilities Officer home screen: equipment items, low-stock items and open problems.
 *
 * @author Player J
 */
public class FacilitiesDashboard extends DashboardPanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Problem ID", "Category", "Location", "Status"};

    private final AppServices services;
    private final SummaryCard itemsCard = addCard("Equipment items");
    private final SummaryCard lowStockCard = addCard("Low stock items");
    private final SummaryCard problemsCard = addCard("Open problems");

    /** Builds the dashboard. */
    public FacilitiesDashboard(AppServices services) {
        super("Open facility problems", COLUMNS);
        this.services = services;
        addQuickAction(MenuItem.EQUIPMENT_INVENTORY);
        addQuickAction(MenuItem.MANAGE_PROBLEMS);
        addQuickAction(MenuItem.STOCK_REPORT);
    }

    @Override
    protected List<String[]> loadSummary() throws SdamsException {
        List<Equipment> items = services.getEquipmentService().getAll();
        int lowStock = 0;
        for (Equipment item : items) {
            if (item.isLowStock()) {
                lowStock++;
            }
        }
        List<String[]> rows = new ArrayList<>();
        for (FacilityProblem problem : services.getFacilityProblemService().getAll()) {
            if (problem.isOpen()) {
                rows.add(new String[] {problem.getId(), problem.getCategory().getDisplayName(),
                    problem.getLocation(), problem.getStatus().name()});
            }
        }
        itemsCard.setValue(String.valueOf(items.size()));
        lowStockCard.setValue(String.valueOf(lowStock)); // EXTRA: low-stock count on the dashboard
        problemsCard.setValue(String.valueOf(rows.size()));
        return rows;
    }
}
