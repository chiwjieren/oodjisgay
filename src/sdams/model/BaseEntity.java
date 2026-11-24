package sdams.model;

import sdams.model.interfaces.FileRecord;
import sdams.model.interfaces.Searchable;

/**
 * Parent of every record. Holds the ID and compares records by ID.
 *
 * @author Player H
 */
public abstract class BaseEntity implements FileRecord, Searchable { // OOP: abstract class + interfaces

    private final String id; // OOP: final - an ID never changes

    /** Only subclasses can call this. */
    protected BaseEntity(String id) {
        this.id = id;
    }

    /** Returns the record ID, e.g. U001. */
    public String getId() {
        return id;
    }

    // OOP: overriding equals/hashCode - two objects with the same ID are the same record
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BaseEntity entity = (BaseEntity) other;
        return id.equals(entity.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id;
    }
}
