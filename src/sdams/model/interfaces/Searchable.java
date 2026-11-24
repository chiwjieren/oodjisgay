package sdams.model.interfaces;

/**
 * Something that can be matched against a search keyword.
 *
 * @author Player H
 */
public interface Searchable { // OOP: interface

    /** Returns true if this record contains the lower-case keyword. */
    boolean matches(String keyword);
}
