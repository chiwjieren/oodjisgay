package sdams.view.attendance;

import java.awt.Component;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import sdams.model.AttendanceSummary;
import sdams.model.User;
import sdams.service.WebClient;
import sdams.util.Constants;
import sdams.view.common.UiHelper;

/**
 * Writes a low-attendance warning letter and opens it in the computer's email app, addressed to the student.
 * Java has no email sender of its own, so the officer checks the letter and clicks Send there.
 *
 * @author Player C
 */
public final class WarningEmail { // EXTRA: low-attendance warning email

    private WarningEmail() {
    }

    /** Opens the email app with the letter, or shows an error if there is none. */
    public static void open(Component parent, User student, AttendanceSummary summary) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.MAIL)) {
            UiHelper.showError(parent, Constants.MSG_NO_EMAIL_APP);
            return;
        }
        try {
            Desktop.getDesktop().mail(URI.create(buildLink(student, summary)));
        } catch (IOException e) {
            UiHelper.showError(parent, Constants.MSG_NO_EMAIL_APP);
        }
    }

    /** Returns a mailto: link with the address, subject and letter, e.g. mailto:ali@mail.com?subject=... */
    public static String buildLink(User student, AttendanceSummary summary) {
        int total = summary.getAttended() + summary.getAbsent();
        String letter = String.format(Constants.WARNING_LETTER, student.getFullName(),
                summary.getAttendancePercent(), Constants.LOW_ATTENDANCE_PERCENT, summary.getAttended(), total,
                summary.getLate(), summary.getAbsent());
        return "mailto:" + student.getEmail() + "?subject=" + encode(Constants.WARNING_SUBJECT)
                + "&body=" + encode(letter);
    }

    // Email links need %20 for a space; the web form encoding gives +
    private static String encode(String text) {
        return WebClient.encode(text).replace("+", "%20");
    }
}
