package sdams.view.facilities;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.Equipment;
import sdams.model.enums.EquipmentCategory;
import sdams.model.enums.EquipmentCondition;
import sdams.service.EquipmentService;
import sdams.util.Constants;
import sdams.view.common.BaseFormDialog;

/**
 * Facilities Officer: add an equipment item or edit one.
 *
 * @author Player J
 */
public class EquipmentFormDialog extends BaseFormDialog { // OOP: inheritance

    private final EquipmentService equipmentService;
    private final Equipment existingItem; // null when adding
    private final JTextField nameField = new JTextField();
    private final JComboBox<EquipmentCategory> categoryBox = new JComboBox<>(EquipmentCategory.values());
    private final JTextField quantityField = new JTextField();
    private final JTextField minStockField = new JTextField();
    private final JComboBox<EquipmentCondition> conditionBox = new JComboBox<>(EquipmentCondition.values());

    /** existingItem is null for Add, or the item to edit. */
    public EquipmentFormDialog(Component parent, EquipmentService equipmentService, Equipment existingItem) {
        super(parent, existingItem == null ? "Add Equipment" : "Edit Equipment");
        this.equipmentService = equipmentService;
        this.existingItem = existingItem;
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_NAME, nameField);
        addField(Constants.FIELD_CATEGORY, categoryBox);
        addField(Constants.FIELD_QUANTITY, quantityField);
        addField(Constants.FIELD_MIN_STOCK, minStockField);
        addField(Constants.FIELD_CONDITION, conditionBox);
        if (existingItem != null) {
            nameField.setText(existingItem.getName());
            categoryBox.setSelectedItem(existingItem.getCategory());
            quantityField.setText(String.valueOf(existingItem.getQuantity()));
            minStockField.setText(String.valueOf(existingItem.getMinStockLevel()));
            conditionBox.setSelectedItem(existingItem.getCondition());
        }
    }

    // OOP: polymorphism (overriding) - this dialog saves an equipment item
    @Override
    protected void onSave() throws SdamsException {
        EquipmentCategory category = (EquipmentCategory) categoryBox.getSelectedItem();
        EquipmentCondition condition = (EquipmentCondition) conditionBox.getSelectedItem();
        if (existingItem == null) {
            equipmentService.addEquipment(nameField.getText(), category, quantityField.getText(),
                    minStockField.getText(), condition);
        } else {
            equipmentService.updateEquipment(existingItem.getId(), nameField.getText(), category,
                    quantityField.getText(), minStockField.getText(), condition);
        }
    }
}
