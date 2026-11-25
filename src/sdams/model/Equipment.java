package sdams.model;

import java.time.LocalDate;
import sdams.exception.ValidationException;
import sdams.model.enums.EquipmentCategory;
import sdams.model.enums.EquipmentCondition;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * A training equipment item with its stock level and condition.
 *
 * @author Player J
 */
public class Equipment extends BaseEntity { // OOP: inheritance

    private String name;
    private EquipmentCategory category;
    private int quantity;
    private int minStockLevel;
    private EquipmentCondition condition;
    private LocalDate lastUpdated;

    // OOP: constructor overloading + this(...) - a new item is dated today
    /** Creates a new item. The quantity and minimum stock are checked by their setters. */
    public Equipment(String id, String name, EquipmentCategory category, int quantity,
            int minStockLevel, EquipmentCondition condition) throws ValidationException {
        this(id, name, category, quantity, minStockLevel, condition, LocalDate.now());
        // OOP: encapsulation - new data goes through the validating setters
        setQuantity(quantity);
        setMinStockLevel(minStockLevel);
    }

    /** Creates an item loaded from the file. */
    public Equipment(String id, String name, EquipmentCategory category, int quantity,
            int minStockLevel, EquipmentCondition condition, LocalDate lastUpdated) {
        super(id);
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.minStockLevel = minStockLevel;
        this.condition = condition;
        this.lastUpdated = lastUpdated;
    }

    /** Returns true if there are fewer items than the minimum. */
    public boolean isLowStock() {
        return quantity < minStockLevel;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), name, category.name(),
                String.valueOf(quantity), String.valueOf(minStockLevel), condition.name(),
                DateUtil.formatDate(lastUpdated));
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || name.toLowerCase().contains(keyword)
                || category.getDisplayName().toLowerCase().contains(keyword);
    }

    /** Returns the name. */
    public String getName() {
        return name;
    }

    /** Sets the name. */
    public void setName(String name) {
        this.name = name;
    }

    /** Returns the category. */
    public EquipmentCategory getCategory() {
        return category;
    }

    /** Sets the category. */
    public void setCategory(EquipmentCategory category) {
        this.category = category;
    }

    /** Returns the quantity. */
    public int getQuantity() {
        return quantity;
    }

    /** Sets the quantity. It can't be negative. */
    public void setQuantity(int quantity) throws ValidationException {
        if (quantity < 0) {
            throw new ValidationException(Constants.FIELD_QUANTITY, Constants.MSG_WHOLE_NUMBER);
        }
        this.quantity = quantity;
    }

    /** Returns the minimum stock level. */
    public int getMinStockLevel() {
        return minStockLevel;
    }

    /** Sets the minimum stock level. It can't be negative. */
    public void setMinStockLevel(int minStockLevel) throws ValidationException {
        if (minStockLevel < 0) {
            throw new ValidationException(Constants.FIELD_MIN_STOCK, Constants.MSG_WHOLE_NUMBER);
        }
        this.minStockLevel = minStockLevel;
    }

    /** Returns the condition. */
    public EquipmentCondition getCondition() {
        return condition;
    }

    /** Sets the condition. */
    public void setCondition(EquipmentCondition condition) {
        this.condition = condition;
    }

    /** Returns the date of the last change. */
    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    /** Sets the date of the last change. */
    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
