package sdams.service;

import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Equipment;
import sdams.model.enums.EquipmentCategory;
import sdams.model.enums.EquipmentCondition;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;
import sdams.util.Validator;

/**
 * Manages the equipment inventory in equipment.txt.
 *
 * @author Player J
 */
public class EquipmentService extends BaseService<Equipment> { // OOP: inheritance

    private static final int FIELD_COUNT = 7;

    /** Uses equipment.txt and the EQ prefix. */
    public EquipmentService(FileHandler fileHandler) {
        super(fileHandler, Constants.EQUIPMENT_FILE, Constants.EQUIPMENT_PREFIX);
    }

    @Override
    protected Equipment parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new Equipment(parts[0], parts[1], EquipmentCategory.valueOf(parts[2]),
                Integer.parseInt(parts[3]), Integer.parseInt(parts[4]),
                EquipmentCondition.valueOf(parts[5]), DateUtil.parseDate(parts[6]));
    }

    /** Validates the form values and saves a new item. */
    public Equipment addEquipment(String name, EquipmentCategory category, String quantity, String minStock,
            EquipmentCondition condition) throws SdamsException {
        Equipment equipment = readForm(nextId(), name, category, quantity, minStock, condition);
        add(equipment);
        return equipment;
    }

    /** Validates the form values and saves the changes to an item. Today becomes its last-updated date. */
    public void updateEquipment(String equipmentId, String name, EquipmentCategory category, String quantity,
            String minStock, EquipmentCondition condition) throws SdamsException {
        findById(equipmentId); // throws if the item was deleted meanwhile
        update(readForm(equipmentId, name, category, quantity, minStock, condition));
    }

    /** Deletes an item for good (hard delete, after the screen asks for confirmation). */
    public void deleteEquipment(String equipmentId) throws SdamsException {
        delete(equipmentId);
    }

    // Same rules for Add and Edit. The new-item constructor dates it today.
    private Equipment readForm(String id, String name, EquipmentCategory category, String quantityText,
            String minStockText, EquipmentCondition condition) throws ValidationException {
        String cleanName = Validator.requireText(Constants.FIELD_NAME, name);
        Validator.requireSelected(Constants.FIELD_CATEGORY, category);
        int quantity = Validator.requireWholeNumber(Constants.FIELD_QUANTITY, quantityText);
        int minStock = Validator.requireWholeNumber(Constants.FIELD_MIN_STOCK, minStockText);
        Validator.requireSelected(Constants.FIELD_CONDITION, condition);
        return new Equipment(id, cleanName, category, quantity, minStock, condition);
    }
}
