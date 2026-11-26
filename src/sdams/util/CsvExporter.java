package sdams.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.FileFormatException;
import sdams.model.interfaces.Reportable;

/**
 * Saves report rows to a .csv file that opens in Excel.
 *
 * @author Player H
 */
public final class CsvExporter { // EXTRA: CSV export

    private static final String SEPARATOR = ",";
    private static final String QUOTE = "\"";
    private static final String UTF8_BOM = "\uFEFF"; // tells Excel the file is UTF-8, so names like Zoë show right

    private CsvExporter() {
    }

    // OOP: interface polymorphism - any Reportable row can be exported, whatever its class
    /** Writes the headers, then one line per row. Every value is quoted, so commas in names are safe. */
    public static <T extends Reportable> void export(Path file, String[] headers, List<T> rows)
            throws FileFormatException {
        List<String> lines = new ArrayList<>();
        lines.add(UTF8_BOM + toCsvLine(headers));
        for (T row : rows) {
            lines.add(toCsvLine(row.toReportRow()));
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FileFormatException(String.format(Constants.MSG_SAVE_FAILED, file));
        }
    }

    // "Lim, Sarah" stays one cell; a quote inside a value is written twice, as CSV requires
    private static String toCsvLine(String[] values) {
        List<String> cells = new ArrayList<>();
        for (String value : values) {
            cells.add(QUOTE + value.replace(QUOTE, QUOTE + QUOTE) + QUOTE);
        }
        return String.join(SEPARATOR, cells);
    }
}
