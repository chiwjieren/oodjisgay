package sdams.service;

import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.FileFormatException;
import sdams.exception.RecordNotFoundException;
import sdams.exception.SdamsException;
import sdams.model.BaseEntity;
import sdams.util.Constants;
import sdams.util.FileHandler;
import sdams.util.IdGenerator;

/**
 * Shared file work for every service: load, find, search, add, update, delete.
 * A subclass only says how to turn one line into an object.
 *
 * @param <T> the record type this service stores
 * @author Player H
 */
public abstract class BaseService<T extends BaseEntity> { // OOP: abstract class + generics

    private final FileHandler fileHandler; // OOP: composition - a service has a FileHandler
    private final String fileName;
    private final String idPrefix;

    // OOP: access modifiers - private fields, protected helpers for subclasses, public API for screens
    /** Sets the file and ID prefix this service uses. */
    protected BaseService(FileHandler fileHandler, String fileName, String idPrefix) {
        this.fileHandler = fileHandler;
        this.fileName = fileName;
        this.idPrefix = idPrefix;
    }

    /** Turns the parts of one line into an object. Each service writes its own. */
    protected abstract T parseLine(String[] parts) throws FileFormatException;

    /** Throws if a line has the wrong number of fields. */
    protected void checkFieldCount(String[] parts, int expected) throws FileFormatException {
        if (parts.length != expected) {
            throw new FileFormatException("Expected " + expected + " fields but found " + parts.length + ".");
        }
    }

    /** Runs after loading. Services that need to fix data (e.g. past classes) override it. */
    protected void afterLoad(List<T> items) throws SdamsException {
    }

    // OOP: final template method - subclasses fill in parseLine, the steps stay the same
    /** Reads the file again and returns every valid record. Bad lines are skipped. */
    public final List<T> getAll() throws SdamsException {
        List<T> items = new ArrayList<>();
        List<String> lines = fileHandler.readAllLines(fileName);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                items.add(parseLine(line.split(Constants.DELIMITER_REGEX, -1)));
            } catch (FileFormatException | IllegalArgumentException | DateTimeException e) {
                // OOP: exception handling - a bad number, date or enum value in one line must not stop the app
                System.err.println("Skipped line " + (i + 1) + " of " + fileName + ": " + e.getMessage());
            }
        }
        afterLoad(items);
        return items;
    }

    /** Returns the record with this ID. */
    public T findById(String id) throws SdamsException {
        for (T item : getAll()) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        throw new RecordNotFoundException(String.format(Constants.MSG_RECORD_NOT_FOUND, id));
    }

    /** Returns the record with this ID, or null if there is none. Used to show names in tables. */
    public T findOrNull(String id) throws SdamsException {
        for (T item : getAll()) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    /** Returns records that contain the keyword. An empty keyword returns all. */
    public List<T> search(String keyword) throws SdamsException {
        String lowerKeyword = keyword.trim().toLowerCase();
        List<T> results = new ArrayList<>();
        for (T item : getAll()) {
            if (item.matches(lowerKeyword)) {
                results.add(item);
            }
        }
        return results;
    }

    /** Adds a new record to the file. */
    protected void add(T item) throws SdamsException {
        List<T> items = getAll();
        items.add(item);
        saveAll(items);
    }

    /** Replaces the record that has the same ID. */
    protected void update(T item) throws SdamsException {
        List<T> items = getAll();
        // Compare IDs, not equals(): a user whose role changed is a different subclass
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(item.getId())) {
                items.set(i, item);
                saveAll(items);
                return;
            }
        }
        throw new RecordNotFoundException(String.format(Constants.MSG_RECORD_NOT_FOUND, item.getId()));
    }

    /** Removes the record with this ID. */
    protected void delete(String id) throws SdamsException {
        List<T> items = getAll();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(id)) {
                items.remove(i);
                saveAll(items);
                return;
            }
        }
        throw new RecordNotFoundException(String.format(Constants.MSG_RECORD_NOT_FOUND, id));
    }

    /** Writes every record back to the file. */
    protected void saveAll(List<T> items) throws SdamsException {
        List<String> lines = new ArrayList<>();
        for (T item : items) {
            lines.add(item.toFileLine()); // OOP: polymorphism - each type writes its own line
        }
        fileHandler.writeAllLines(fileName, lines);
    }

    /** Returns the next free ID, e.g. BK004. */
    protected String nextId() throws SdamsException {
        List<String> ids = new ArrayList<>();
        for (T item : getAll()) {
            ids.add(item.getId());
        }
        return IdGenerator.nextId(idPrefix, ids);
    }
}
