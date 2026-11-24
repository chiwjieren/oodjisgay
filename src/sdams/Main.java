package sdams;

import javax.swing.SwingUtilities;
import sdams.exception.SdamsException;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.FileHandler;
import sdams.view.common.LoginFrame;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Starts SDAMS: prepares the data files and opens the login window.
 *
 * @author Player H
 */
public class Main {

    /** Program entry point. */
    public static void main(String[] args) {
        // Swing must run on its own thread
        SwingUtilities.invokeLater(() -> start());
    }

    private static void start() {
        Theme.applyLookAndFeel();
        FileHandler fileHandler = new FileHandler(); // OOP: objects
        AppServices services = new AppServices(fileHandler);
        try {
            for (String fileName : Constants.ALL_DATA_FILES) {
                fileHandler.ensureFileExists(fileName);
            }
            services.getUserService().ensureDefaultManager();
        } catch (SdamsException e) {
            UiHelper.showError(null, Constants.MSG_START_FAILED + e.getMessage());
            return;
        }
        new LoginFrame(services).setVisible(true);
    }
}
