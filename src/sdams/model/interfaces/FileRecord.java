package sdams.model.interfaces;

/**
 * Something that can be saved as one line of a text file.
 *
 * @author Player H
 */
public interface FileRecord { // OOP: interface

    /** Returns this record as one pipe-separated line. */
    String toFileLine();
}
