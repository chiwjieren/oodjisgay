import java.time.LocalDate;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.model.enums.ClassTitle;
import sdams.model.enums.Discipline;
import sdams.model.enums.Room;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * Dev tool: checks the class rules (drop-downs, clashes, locked classes) and instructor changes. Run by RuleChecks.
 *
 * @author Player J
 */
public class ClassRuleChecks {

    private final RuleChecks log;
    private final AppServices services;

    /** Runs against the services of a copied data folder. */
    public ClassRuleChecks(RuleChecks log, AppServices services) {
        this.log = log;
        this.services = services;
    }

    /** Runs every check. */
    public void runAll() throws SdamsException {
        System.out.println("-- Class rules --");
        String inThreeDays = DateUtil.formatDate(LocalDate.now().plusDays(3));
        // CL004 is Karate Kata in Dojo 1, in 3 days, 18:00 - 19:30, taught by U004
        expectAddRefused("Title from another discipline", "U005", ClassTitle.KARATE_KATA, Discipline.JUDO,
                inThreeDays, "08:00", Room.DOJO_2, Constants.MSG_TITLE_DISCIPLINE);
        expectAddRefused("Room already booked (Dojo 1 at 18:30)", "U015", ClassTitle.JUDO_BASICS, Discipline.JUDO,
                inThreeDays, "18:30", Room.DOJO_1, Constants.MSG_ROOM_CLASH);
        expectChangeRefused("Edit a completed class (CL001)", "CL001", Constants.MSG_CLASS_COMPLETED);
        expectChangeRefused("Edit a cancelled class (CL006)", "CL006", Constants.MSG_CLASS_ALREADY_CANCELLED);
        boolean found = false;
        for (ClassSession classSession : services.getClassService().getClassesForAttendance(
                LocalDate.now().minusDays(1))) {
            found = found || classSession.getId().equals("CL008");
        }
        log.check("Attendance date picker: yesterday lists CL008", found);
        checkBookedClassTimeLocked();
        checkInstructorDisciplineLocked();
    }

    // CL004 (in 3 days) has one booking, so it can't move to another day
    private void checkBookedClassTimeLocked() {
        String name = "Move a booked class (CL004) to another day";
        try {
            services.getClassService().updateClass("CL004", "U004", ClassTitle.KARATE_KATA, Discipline.KARATE,
                    DateUtil.formatDate(LocalDate.now().plusDays(4)), "18:00", "19:30", Room.DOJO_1, "10",
                    "50.00", 1);
            log.failNoError(name);
        } catch (SdamsException e) {
            log.checkMessage(name, Constants.MSG_TIME_LOCKED, e);
        }
    }

    // U004 (Karate) still teaches CL004, so the admin can't switch them to Judo
    private void checkInstructorDisciplineLocked() throws SdamsException {
        String name = "Change discipline of an instructor with classes (U004)";
        User kenji = services.getUserService().findById("U004");
        try {
            services.getUserService().updateUser("U004", Role.INSTRUCTOR, kenji.getFullName(), kenji.getEmail(),
                    kenji.getPhone(), kenji.getStatus(), Discipline.JUDO.name());
            log.failNoError(name);
        } catch (SdamsException e) {
            log.checkMessage(name, Constants.MSG_INSTRUCTOR_HAS_CLASSES, e);
        }
    }

    private void expectAddRefused(String name, String instructorId, ClassTitle title, Discipline discipline,
            String date, String start, Room room, String expectedMessage) {
        try {
            services.getClassService().addClass(instructorId, title, discipline, date, start, "21:00", room,
                    "5", "40");
            log.failNoError(name);
        } catch (SdamsException e) {
            log.checkMessage(name, expectedMessage, e);
        }
    }

    private void expectChangeRefused(String name, String classId, String expectedMessage) {
        try {
            services.getClassService().findChangeableClass(classId, "U004");
            log.failNoError(name);
        } catch (SdamsException e) {
            log.checkMessage(name, expectedMessage, e);
        }
    }
}
