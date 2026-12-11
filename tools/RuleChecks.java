import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.AttendanceSummary;
import sdams.model.User;
import sdams.view.attendance.WarningEmail;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.FileHandler;
import sdams.util.IdGenerator;
import sdams.util.Validator;

/**
 * Dev-only test runner (not part of the app). Runs the pack §13.2 scenarios and the main rules
 * against a temporary copy of data/ and prints PASS or FAIL for each. Run it with test.bat / test.sh.
 *
 * @author Player H
 */
public class RuleChecks {

    private int passed;
    private int failed;

    /** Copies the sample data to a temp folder, runs every check and exits with 1 if any failed. */
    public static void main(String[] args) throws IOException, SdamsException {
        String folder = copySampleData();
        RuleChecks checks = new RuleChecks();
        checks.runValidatorChecks();
        OnlinePaymentChecks.FakeGateway gateway = new OnlinePaymentChecks.FakeGateway();
        AppServices services = new AppServices(new FileHandler(folder), gateway);
        new WorkflowChecks(checks, services, folder).runAll();
        new ClassRuleChecks(checks, services).runAll();
        new OnlinePaymentChecks(checks, services, gateway).runAll();
        checks.runWarningEmailCheck(services);
        System.out.println();
        System.out.println(checks.passed + " passed, " + checks.failed + " failed");
        if (checks.failed > 0) {
            System.exit(1); // lets test.bat / test.sh report a failure
        }
    }

    // The email app itself can't be tested, so check the link it is given
    private void runWarningEmailCheck(AppServices services) throws SdamsException {
        System.out.println("-- Warning email --");
        for (AttendanceSummary summary : services.getAttendanceService().getTotalsByStudent()) {
            if (summary.isLowAttendance()) {
                User student = services.getUserService().findById(summary.getKey());
                String link = WarningEmail.buildLink(student, summary);
                check("Warning email to " + student.getUsername() + " has the address, subject and percentage",
                        link.startsWith("mailto:" + student.getEmail() + "?subject=Attendance%20warning")
                        && link.contains(summary.getAttendancePercent() + "%25") && !link.contains("+"));
                return;
            }
        }
        check("Sample data has a low-attendance student", false);
    }

    /** Records a check whose result is true when it passed. */
    public void check(String name, boolean passedCheck) {
        if (passedCheck) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    /** Records a check that expected an error with exactly this message. */
    public void checkMessage(String name, String expectedMessage, SdamsException error) {
        check(name + " -> \"" + error.getMessage() + "\"", expectedMessage.equals(error.getMessage()));
    }

    /** Records a check that expected an error but none came. */
    public void failNoError(String name) {
        check(name + " (no error was raised)", false);
    }

    // Validator and IdGenerator: the shared input rules from pack §7
    private void runValidatorChecks() {
        System.out.println("-- Validation rules --");
        expectInvalid("Empty text is refused", Constants.MSG_REQUIRED, "Name", "   ");
        expectInvalid("The | character is refused", Constants.MSG_NO_PIPE, "Name", "Ann|x");
        try {
            Validator.requireEmail(Constants.FIELD_EMAIL, "ann.com");
            failNoError("Bad email");
        } catch (SdamsException e) {
            checkMessage("Bad email", Constants.MSG_EMAIL, e);
        }
        try {
            Validator.requireDate(Constants.FIELD_DATE, "31/02/2027");
            failNoError("Invalid date 31/02/2027");
        } catch (SdamsException e) {
            checkMessage("Invalid date 31/02/2027", Constants.MSG_DATE, e);
        }
        try {
            Validator.requireAmount(Constants.FIELD_FEE, "10.123");
            failNoError("Amount with 3 decimals");
        } catch (SdamsException e) {
            checkMessage("Amount with 3 decimals", Constants.MSG_AMOUNT, e);
        }
        List<String> ids = new ArrayList<>();
        check("First ID is BK001", "BK001".equals(IdGenerator.nextId(Constants.BOOKING_PREFIX, ids)));
        ids.add("BK001");
        ids.add("BK009");
        check("Next ID after BK009 is BK010", "BK010".equals(IdGenerator.nextId(Constants.BOOKING_PREFIX, ids)));
    }

    private void expectInvalid(String name, String expectedMessage, String field, String value) {
        try {
            Validator.requireText(field, value);
            failNoError(name);
        } catch (SdamsException e) {
            checkMessage(name, expectedMessage, e);
        }
    }

    // Works on a copy, so the real sample data is never changed by the checks
    private static String copySampleData() throws IOException {
        Path folder = Files.createTempDirectory("sdams-checks");
        for (String fileName : Constants.ALL_DATA_FILES) {
            Files.copy(Paths.get(Constants.DATA_FOLDER, fileName), folder.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        System.out.println("Using a copy of the sample data in " + folder);
        return folder.toString();
    }
}
