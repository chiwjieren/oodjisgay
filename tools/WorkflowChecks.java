import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.FacilityProblem;
import sdams.model.RevenueRow;
import sdams.model.User;
import sdams.model.Rating;
import sdams.model.enums.AttendanceStatus;
import sdams.model.enums.BookingStatus;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.ClassTitle;
import sdams.model.enums.Discipline;
import sdams.model.enums.Location;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.model.enums.ProblemCategory;
import sdams.model.enums.ProblemStatus;
import sdams.model.enums.Role;
import sdams.model.enums.Room;
import sdams.model.enums.UserStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

/**
 * Dev-only: the pack §13.2 scenarios, driven through the services the screens use.
 *
 * @author Player H
 */
public class WorkflowChecks {

    private static final String[][] SAMPLE_LOGINS = {
        {"manager", "manager123"}, {"admin", "admin123"}, {"kenji", "instructor123"},
        {"alif", "student123"}, {"facilities", "facilities123"}, {"attendance", "attendance123"}
    };
    private static final String INSTRUCTOR = "U004";
    private static final String OFFICER_FACILITIES = "U013";
    private static final String STUDENT = "U011";
    private static final String OFFICER = "U014";

    private final RuleChecks log;
    private final AppServices services;
    private final String folder;
    private String newClassId;

    /** Runs against the services of a copied data folder. */
    public WorkflowChecks(RuleChecks log, AppServices services, String folder) {
        this.log = log;
        this.services = services;
        this.folder = folder;
    }

    /** Runs every scenario in the order of pack §13.2. */
    public void runAll() throws SdamsException {
        checkLogins();
        checkClassWorkflow();
        checkFacilityWorkflow();
        checkValidation();
        checkBookingRules();
        checkDeleteAndCancel();
        checkPersistence();
    }

    private void checkLogins() throws SdamsException {
        System.out.println("-- Login and menus --");
        Role[] roles = {Role.MANAGER, Role.ADMIN, Role.INSTRUCTOR, Role.STUDENT, Role.FACILITIES, Role.ATTENDANCE};
        for (int i = 0; i < SAMPLE_LOGINS.length; i++) {
            User user = services.getAuthService().login(SAMPLE_LOGINS[i][0], SAMPLE_LOGINS[i][1]);
            log.check(SAMPLE_LOGINS[i][0] + " logs in as " + roles[i].getDisplayName() + " with "
                    + user.getMenuItems().size() + " menu items", user.getRole() == roles[i]);
        }
        try {
            services.getAuthService().login("admin", "wrong-password");
            log.failNoError("Wrong password");
        } catch (SdamsException e) {
            log.checkMessage("Wrong password", Constants.MSG_LOGIN_FAILED, e);
        }
    }

    // Instructor adds -> student books and pays -> officer marks present -> student rates -> revenue
    private void checkClassWorkflow() throws SdamsException {
        System.out.println("-- Class workflow --");
        String date = DateUtil.formatDate(LocalDate.now().plusDays(2));
        ClassSession added = services.getClassService().addClass(INSTRUCTOR, ClassTitle.WEAPONS_DEFENCE,
                Discipline.OTHER, date, "06:00", "07:00", Room.MAIN_HALL, "5", "35.50");
        newClassId = added.getId();
        log.check("Instructor adds " + newClassId, services.getClassService().findOrNull(newClassId) != null);
        Booking booking = services.getBookingService().bookClass(STUDENT, newClassId);
        services.getBookingService().payBooking(booking.getId(), STUDENT, PaymentMethod.CARD);
        log.check("Student books and pays " + booking.getId(), services.getPaymentService().isPaid(booking.getId()));
        try {
            services.getRatingService().addRating(STUDENT, added, 5, "");
            log.failNoError("Rating before attendance");
        } catch (SdamsException e) {
            log.checkMessage("Rating before attendance is refused", Constants.MSG_RATE_ATTENDED, e);
        }
        moveClassToYesterday(newClassId); // attendance is only taken once a class has started
        ClassSession started = services.getClassService().findById(newClassId);
        services.getAttendanceService().markAttendance(booking, started, AttendanceStatus.PRESENT, OFFICER);
        log.check("Attendance Officer marks the student present",
                services.getAttendanceService().hasAttended(STUDENT, newClassId));
        List<Rating> before = services.getRatingService().getByInstructor(started.getInstructorId());
        services.getRatingService().addRating(STUDENT, started, 4, "Good class");
        List<Rating> after = services.getRatingService().getByInstructor(started.getInstructorId());
        double expected = (services.getRatingService().getAverageScore(before) * before.size() + 4) / after.size();
        log.check("Instructor's overall score includes the new rating", after.size() == before.size() + 1
                && Math.abs(services.getRatingService().getAverageScore(after) - expected) < 0.001);
        log.check("Student rates the instructor after attendance",
                services.getRatingService().getByStudent(STUDENT).size() > 0);
        LocalDate today = LocalDate.now();
        boolean inRevenue = false;
        for (RevenueRow row : services.getReportService().getRevenue(today.getYear(), today.getMonthValue())) {
            if (row.getClassTitle().equals(ClassTitle.WEAPONS_DEFENCE.getDisplayName()) && row.getRegistrations() == 1
                    && row.getRevenue() == 35.5) {
                inRevenue = true;
            }
        }
        log.check("Revenue report shows 1 registration and RM 35.50", inRevenue);
    }

    // Simulates time passing by editing the class line, as only a test may do
    private void moveClassToYesterday(String classId) throws SdamsException {
        FileHandler fileHandler = new FileHandler(folder);
        List<String> lines = new ArrayList<>();
        String yesterday = DateUtil.formatDate(LocalDate.now().minusDays(1));
        for (String line : fileHandler.readAllLines(Constants.CLASSES_FILE)) {
            String[] parts = line.split(Constants.DELIMITER_REGEX, -1);
            if (parts[0].equals(classId)) {
                parts[4] = yesterday;
                line = String.join(Constants.DELIMITER, parts);
            }
            lines.add(line);
        }
        fileHandler.writeAllLines(Constants.CLASSES_FILE, lines);
    }

    private void checkFacilityWorkflow() throws SdamsException {
        System.out.println("-- Facility workflow --");
        FacilityProblem problem = services.getFacilityProblemService().reportProblem(INSTRUCTOR,
                ProblemCategory.LIGHTING, "Light flickers", Location.MAIN_HALL);
        services.getFacilityProblemService().updateByOfficer(problem.getId(), ProblemStatus.IN_PROGRESS, OFFICER_FACILITIES, "");
        log.check("Instructor sees IN_PROGRESS", reporterSees(problem.getId(), ProblemStatus.IN_PROGRESS));
        services.getFacilityProblemService().updateByOfficer(problem.getId(), ProblemStatus.RESOLVED, OFFICER_FACILITIES, "Fixed");
        log.check("Instructor sees RESOLVED", reporterSees(problem.getId(), ProblemStatus.RESOLVED));
    }

    private boolean reporterSees(String problemId, ProblemStatus status) throws SdamsException {
        for (FacilityProblem problem : services.getFacilityProblemService().getByReporter(INSTRUCTOR)) {
            if (problem.getId().equals(problemId)) {
                return problem.getStatus() == status;
            }
        }
        return false;
    }

    private void checkValidation() throws SdamsException {
        System.out.println("-- Validation (nothing saved) --");
        int usersBefore = services.getUserService().getAll().size();
        String[][] badUsers = {
            {"", "newuser1", "new@sdams.com", Constants.MSG_REQUIRED},
            {"New User", "newuser2", "new.sdams.com", Constants.MSG_EMAIL},
            {"New User", "ALIF", "new@sdams.com", Constants.MSG_USERNAME_TAKEN},
            {"New|User", "newuser3", "new@sdams.com", Constants.MSG_NO_PIPE}
        };
        for (String[] bad : badUsers) {
            try {
                services.getUserService().addUser(Role.STUDENT, bad[0], bad[1], "secret12", bad[2], "0123456789",
                        UserStatus.ACTIVE, "");
                log.failNoError("Add student " + bad[0] + "/" + bad[1]);
            } catch (SdamsException e) {
                log.checkMessage("Add student refused", bad[3], e);
            }
        }
        log.check("No user was saved", services.getUserService().getAll().size() == usersBefore);
    }

    private void checkBookingRules() {
        System.out.println("-- Booking rules --");
        expectBookingRefused("Book a full class (CL005)", "CL005", Constants.MSG_CLASS_FULL);
        expectBookingRefused("Book a cancelled class (CL006)", "CL006", Constants.MSG_CLASS_CANCELLED);
        expectBookingRefused("Book a past class (CL001)", "CL001", Constants.MSG_CLASS_STARTED);
        try {
            services.getBookingService().bookClass("U008", "CL004");
            log.failNoError("Book the same class twice");
        } catch (SdamsException e) {
            log.checkMessage("Book the same class twice", Constants.MSG_ALREADY_BOOKED, e);
        }
    }

    private void expectBookingRefused(String name, String classId, String expectedMessage) {
        try {
            services.getBookingService().bookClass(STUDENT, classId);
            log.failNoError(name);
        } catch (SdamsException e) {
            log.checkMessage(name, expectedMessage, e);
        }
    }

    private void checkDeleteAndCancel() throws SdamsException {
        System.out.println("-- Delete and cancel --");
        // U009 has a paid booking (BK008) on the full class CL005 and a past booking (BK002) on CL001
        services.getUserService().deactivateUser("U009");
        log.check("Deleted student: upcoming booking BK008 cancelled and payment PY007 refunded",
                services.getBookingService().findById("BK008").getStatus() == BookingStatus.CANCELLED
                && services.getPaymentService().findById("PY007").getStatus() == PaymentStatus.REFUNDED);
        log.check("Deleted student: full class CL005 is open again",
                services.getClassService().findById("CL005").getStatus() == ClassStatus.OPEN);
        log.check("Deleted student: past booking BK002 kept",
                services.getBookingService().findById("BK002").getStatus() == BookingStatus.BOOKED);
        try {
            services.getAuthService().login("meiling", "student123");
            log.failNoError("Deleted user logs in");
        } catch (SdamsException e) {
            log.checkMessage("Deleted (inactive) user can't log in", Constants.MSG_ACCOUNT_INACTIVE, e);
        }
        services.getBookingService().cancelClass("CL005", "U005");
        log.check("Cancelled class: booking BK009 cancelled and payment PY008 refunded",
                services.getBookingService().findById("BK009").getStatus() == BookingStatus.CANCELLED
                && services.getPaymentService().findById("PY008").getStatus() == PaymentStatus.REFUNDED);
        Booking booking = services.getBookingService().bookClass(STUDENT, "CL007");
        services.getBookingService().payBooking(booking.getId(), STUDENT, PaymentMethod.CASH);
        services.getBookingService().cancelBooking(booking.getId(), STUDENT);
        log.check("Cancelled paid booking is refunded", !services.getPaymentService().isPaid(booking.getId()));
    }

    // A fresh set of services reads the files again, like closing and reopening the app
    private void checkPersistence() throws SdamsException {
        System.out.println("-- Persistence --");
        AppServices reopened = new AppServices(new FileHandler(folder));
        log.check("New class still there after reopening", reopened.getClassService().findOrNull(newClassId) != null);
        log.check("Inactive user still inactive after reopening",
                !reopened.getUserService().findById("U009").isActive());
    }
}
