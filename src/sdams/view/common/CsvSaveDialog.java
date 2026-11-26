package sdams.view.common;

import java.awt.Component;
import java.io.File;
import java.util.List;
import javax.swing.JFileChooser;
import sdams.exception.SdamsException;
import sdams.model.interfaces.Reportable;
import sdams.util.Constants;
import sdams.util.CsvExporter;

/**
 * Asks where to save a report and writes it as a .csv file. Every report's Export button uses this.
 *
 * @author Player H
 */
public final class CsvSaveDialog { // EXTRA: CSV export

    private CsvSaveDialog() {
    }

    /** Shows a Save dialog in the exports folder, then saves the rows. fileName is the suggested name. */
    public static <T extends Reportable> void save(Component parent, String fileName, String[] headers,
            List<T> rows) {
        if (rows.isEmpty()) {
            UiHelper.showError(parent, Constants.MSG_NOTHING_TO_EXPORT);
            return;
        }
        File folder = new File(Constants.EXPORTS_FOLDER);
        folder.mkdirs(); // if this fails, the dialog simply opens in the user's home folder
        JFileChooser chooser = new JFileChooser(folder);
        chooser.setSelectedFile(new File(Constants.EXPORTS_FOLDER, fileName + Constants.CSV_EXTENSION));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return; // the user pressed Cancel
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(Constants.CSV_EXTENSION)) {
            file = new File(file.getPath() + Constants.CSV_EXTENSION);
        }
        try {
            CsvExporter.export(file.toPath(), headers, rows);
            UiHelper.showInfo(parent, String.format(Constants.MSG_EXPORTED, file.getAbsolutePath()));
        } catch (SdamsException e) {
            UiHelper.showError(parent, e.getMessage());
        }
    }
}
