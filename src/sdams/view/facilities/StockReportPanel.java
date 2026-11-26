package sdams.view.facilities;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Equipment;
import sdams.service.EquipmentService;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.SummaryCard;
import sdams.view.common.WarningRowRenderer;

/**
 * Facilities Officer: stock levels by equipment, searched by ID or name.
 *
 * @author Player J
 */
public class StockReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Equipment ID", "Name", "Quantity", "Min stock", "Stock level"};
    private static final String IN_STOCK = "In stock";
    private static final String LOW_STOCK = "Low stock";
    private static final int LEVEL_COLUMN = 4; // index of "Stock level" in COLUMNS

    private final EquipmentService equipmentService;
    private final SummaryCard itemsCard = new SummaryCard("Equipment items");
    private final SummaryCard lowStockCard = new SummaryCard("Low stock items");

    /** Builds the report. It is read-only, so it has no buttons. */
    public StockReportPanel(EquipmentService equipmentService) {
        super("Equipment Stock Report", "Stock levels by equipment. Search by equipment ID or name.", COLUMNS,
                "items");
        this.equipmentService = equipmentService;
        addSummaryCard(itemsCard);
        addSummaryCard(lowStockCard);
        setCellRenderer(new WarningRowRenderer(LEVEL_COLUMN, LOW_STOCK)); // EXTRA: low-stock rows in red
    }

    // The cards count the rows that are shown, so they follow the search
    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        int lowStockCount = 0;
        List<String[]> rows = new ArrayList<>();
        for (Equipment item : equipmentService.getAll()) {
            boolean idOrNameMatches = item.getId().toLowerCase().contains(keyword)
                    || item.getName().toLowerCase().contains(keyword);
            if (!idOrNameMatches) {
                continue;
            }
            String level = IN_STOCK;
            if (item.isLowStock()) {
                level = LOW_STOCK;
                lowStockCount++;
            }
            rows.add(new String[] {item.getId(), item.getName(), String.valueOf(item.getQuantity()),
                String.valueOf(item.getMinStockLevel()), level});
        }
        itemsCard.setValue(String.valueOf(rows.size()));
        lowStockCard.setValue(String.valueOf(lowStockCount));
        return rows;
    }
}
