package sdams.service;

import sdams.exception.FileFormatException;
import sdams.model.Equipment;
import sdams.model.enums.EquipmentCategory;
import sdams.model.enums.EquipmentCondition;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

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
}
