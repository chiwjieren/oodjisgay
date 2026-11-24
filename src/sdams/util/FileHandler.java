package sdams.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import sdams.exception.FileFormatException;

/**
 * Reads and writes the text files in the data folder (always UTF-8).
 *
 * @author Player H
 */
public class FileHandler {

    private final String dataFolder;

    // OOP: constructor overloading + this(...)
    /** Uses the normal data folder. */
    public FileHandler() {
        this(Constants.DATA_FOLDER);
    }

    /** Uses another folder, e.g. for tests. */
    public FileHandler(String dataFolder) {
        this.dataFolder = dataFolder;
    }

    /** Creates the data folder and the file if they are missing. */
    public void ensureFileExists(String fileName) throws FileFormatException {
        Path path = getPath(fileName);
        try {
            Files.createDirectories(path.getParent());
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new FileFormatException("Could not create " + path + ".");
        }
    }

    /** Returns every line of the file. */
    public List<String> readAllLines(String fileName) throws FileFormatException {
        ensureFileExists(fileName);
        Path path = getPath(fileName);
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FileFormatException("Could not read " + path + ".");
        }
    }

    /** Replaces the whole file with these lines. */
    public void writeAllLines(String fileName, List<String> lines) throws FileFormatException {
        ensureFileExists(fileName);
        Path path = getPath(fileName);
        try {
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FileFormatException("Could not save " + path + ".");
        }
    }

    private Path getPath(String fileName) {
        return Paths.get(dataFolder, fileName);
    }
}
