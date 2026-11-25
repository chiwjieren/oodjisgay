package sdams.view.facilities;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import sdams.exception.SdamsException;
import sdams.model.Equipment;
import sdams.model.enums.EquipmentCategory;
import sdams.service.EquipmentService;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Facilities Officer: add, view, search, update and delete equipment.
 *
 * @author Player J
 */
public class EquipmentPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {
        "Equipment ID", "Name", "Category", "Quantity", "Min stock", "Condition", "Last updated"
    };

    private final EquipmentService equipmentService;
    private final JComboBox<String> categoryFilter = addComboFilter(Constants.FIELD_CATEGORY,
            EquipmentCategory.values());

    /** Builds the screen. */
    public EquipmentPanel(EquipmentService equipmentService) {
        super("Equipment Inventory", "Mats, punching bags, gloves, uniforms and other training equipment.",
                COLUMNS, "items");
        this.equipmentService = equipmentService;
        addButton(Theme.primaryButton("Add equipment")).addActionListener(e -> addItem());
        addButton(Theme.plainButton(Constants.BUTTON_EDIT_SELECTED)).addActionListener(e -> editItem());
        addButton(Theme.dangerButton(Constants.BUTTON_DELETE_SELECTED)).addActionListener(e -> deleteItem());
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (Equipment item : equipmentService.getAll()) {
            if (item.matches(keyword) && comboMatches(categoryFilter, item.getCategory())) {
                rows.add(new String[] {item.getId(), item.getName(), item.getCategory().getDisplayName(),
                    String.valueOf(item.getQuantity()), String.valueOf(item.getMinStockLevel()),
                    item.getCondition().getDisplayName(), DateUtil.formatDate(item.getLastUpdated())});
            }
        }
        return rows;
    }

    private void addItem() {
        if (new EquipmentFormDialog(this, equipmentService, null).open()) {
            refresh();
        }
    }

    private void editItem() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        try {
            if (new EquipmentFormDialog(this, equipmentService, equipmentService.findById(id)).open()) {
                refresh();
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    // Equipment has no history to keep, so it is hard-deleted after a confirmation
    private void deleteItem() {
        String id = getSelectedId();
        if (id == null || !UiHelper.confirm(this, Constants.MSG_CONFIRM_DELETE)) {
            return;
        }
        try {
            equipmentService.deleteEquipment(id);
            refresh();
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
