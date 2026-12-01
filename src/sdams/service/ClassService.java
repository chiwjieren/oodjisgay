package sdams.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.ClassSession;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.ClassTitle;
import sdams.model.enums.Discipline;
import sdams.model.enums.Room;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;
import sdams.util.Validator;

/**
 * Creates, updates and finds class sessions in classes.txt.
 *
 * @author Player J
 */
public class ClassService extends BaseService<ClassSession> { // OOP: inheritance

    private static final int FIELD_COUNT = 11;

    /** Uses classes.txt and the CL prefix. */
    public ClassService(FileHandler fileHandler) {
        super(fileHandler, Constants.CLASSES_FILE, Constants.CLASS_PREFIX);
    }

    // OOP: polymorphism (overriding) - each service reads its own line format
    @Override
    protected ClassSession parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new ClassSession(parts[0], parts[1], ClassTitle.valueOf(parts[2]), Discipline.valueOf(parts[3]),
                DateUtil.parseDate(parts[4]), DateUtil.parseTime(parts[5]), DateUtil.parseTime(parts[6]),
                Room.valueOf(parts[7]), Integer.parseInt(parts[8]), Double.parseDouble(parts[9]),
                ClassStatus.valueOf(parts[10]));
    }

    // A class that has started and isn't cancelled is shown as COMPLETED
    @Override
    protected void afterLoad(List<ClassSession> classes) throws SdamsException {
        boolean changed = false;
        for (ClassSession classSession : classes) {
            if (classSession.isOpenOrFull() && classSession.isPast()) {
                classSession.setStatus(ClassStatus.COMPLETED);
                changed = true;
            }
        }
        if (changed) {
            saveAll(classes);
        }
    }

    /** Validates the form values and saves a new OPEN class. */
    public ClassSession addClass(String instructorId, ClassTitle title, Discipline discipline, String date,
            String startTime, String endTime, Room room, String capacity, String fee) throws SdamsException {
        ClassSession classSession = readForm(nextId(), instructorId, title, discipline, date, startTime,
                endTime, room, capacity, fee);
        checkNoClash(classSession);
        add(classSession);
        return classSession;
    }

    /** Saves changes to one of the instructor's classes. bookedSeats is how many students have booked it. */
    public void updateClass(String classId, String instructorId, ClassTitle title, Discipline discipline,
            String date, String startTime, String endTime, Room room, String capacity, String fee,
            int bookedSeats) throws SdamsException {
        ClassSession oldClass = findChangeableClass(classId, instructorId);
        ClassSession newClass = readForm(classId, instructorId, title, discipline, date,
                startTime, endTime, room, capacity, fee);
        if (newClass.getCapacity() < bookedSeats) {
            throw new ValidationException(Constants.FIELD_CAPACITY,
                    String.format(Constants.MSG_CAPACITY_BELOW_BOOKED, bookedSeats));
        }
        // Booked students may only move between classes of one discipline, so it can't change under them
        if (bookedSeats > 0 && newClass.getDiscipline() != oldClass.getDiscipline()) {
            throw new ValidationException(Constants.FIELD_DISCIPLINE, Constants.MSG_DISCIPLINE_LOCKED);
        }
        // Moving a booked class could put its students in two classes at once
        if (bookedSeats > 0 && !sameTime(oldClass, newClass)) {
            throw new ValidationException(Constants.FIELD_DATE, Constants.MSG_TIME_LOCKED);
        }
        checkNoClash(newClass);
        newClass.setStatus(seatStatus(newClass.getCapacity(), bookedSeats));
        update(newClass);
    }

    /** Returns the class if this instructor teaches it and it can still change (OPEN or FULL). */
    public ClassSession findChangeableClass(String classId, String instructorId) throws SdamsException {
        ClassSession classSession = findById(classId);
        if (!classSession.getInstructorId().equals(instructorId)) {
            throw new BusinessRuleException(Constants.MSG_NOT_YOUR_RECORD);
        }
        checkCanChange(classSession);
        return classSession;
    }

    /** Sets a class to CANCELLED. Call BookingService.cancelClass, which also cancels its bookings. */
    public void markCancelled(String classId) throws SdamsException {
        ClassSession classSession = findById(classId);
        checkCanChange(classSession);
        classSession.setStatus(ClassStatus.CANCELLED);
        update(classSession);
    }

    /** Sets FULL or OPEN after a booking changes. Cancelled and completed classes stay as they are. */
    public void updateSeatStatus(String classId, int bookedSeats) throws SdamsException {
        ClassSession classSession = findById(classId);
        if (classSession.isOpenOrFull()) {
            classSession.setStatus(seatStatus(classSession.getCapacity(), bookedSeats));
            update(classSession);
        }
    }

    /** Returns the classes taught by one instructor. */
    public List<ClassSession> getByInstructor(String instructorId) throws SdamsException {
        List<ClassSession> results = new ArrayList<>();
        for (ClassSession classSession : getAll()) {
            if (classSession.getInstructorId().equals(instructorId)) {
                results.add(classSession);
            }
        }
        return results;
    }

    /** Returns classes that haven't started and aren't cancelled (OPEN or FULL). */
    public List<ClassSession> getUpcomingClasses() throws SdamsException {
        List<ClassSession> results = new ArrayList<>();
        for (ClassSession classSession : getAll()) {
            if (classSession.isOpenOrFull()) {
                results.add(classSession);
            }
        }
        return results;
    }

    /** Returns classes that have started and weren't cancelled, for taking attendance. */
    public List<ClassSession> getClassesForAttendance() throws SdamsException {
        List<ClassSession> results = new ArrayList<>();
        for (ClassSession classSession : getAll()) {
            if (classSession.getStatus() != ClassStatus.CANCELLED && classSession.isPast()) {
                results.add(classSession);
            }
        }
        return results;
    }

    // OOP: polymorphism (overloading) - same list, narrowed to one day
    /** Returns the classes on one day that are ready for attendance. */
    public List<ClassSession> getClassesForAttendance(LocalDate date) throws SdamsException {
        List<ClassSession> results = new ArrayList<>();
        for (ClassSession classSession : getClassesForAttendance()) {
            if (classSession.getDate().equals(date)) {
                results.add(classSession);
            }
        }
        return results;
    }

    /** Returns OPEN classes of the same discipline, other than the current one, for a reschedule. */
    public List<ClassSession> getRescheduleChoices(ClassSession current) throws SdamsException {
        List<ClassSession> results = new ArrayList<>();
        for (ClassSession classSession : getAll()) {
            if (classSession.getStatus() == ClassStatus.OPEN
                    && classSession.getDiscipline() == current.getDiscipline()
                    && !classSession.getId().equals(current.getId())) {
                results.add(classSession);
            }
        }
        return results;
    }

    /** Returns the class title, or the ID if the class no longer exists. */
    public String getTitle(String classId) throws SdamsException {
        ClassSession classSession = findOrNull(classId);
        if (classSession == null) {
            return classId;
        }
        return classSession.getTitle().getDisplayName();
    }

    // Checks every field and builds the class. Same rules for Add and Edit.
    private ClassSession readForm(String id, String instructorId, ClassTitle title, Discipline discipline,
            String dateText, String startText, String endText, Room room, String capacityText,
            String feeText) throws ValidationException {
        Validator.requireSelected(Constants.FIELD_DISCIPLINE, discipline);
        Validator.requireSelected(Constants.FIELD_TITLE, title);
        if (title.getDiscipline() != discipline) {
            throw new ValidationException(Constants.FIELD_TITLE, Constants.MSG_TITLE_DISCIPLINE);
        }
        LocalDate date = Validator.requireDate(Constants.FIELD_DATE, dateText);
        LocalTime start = Validator.requireTime(Constants.FIELD_START_TIME, startText);
        LocalTime end = Validator.requireTime(Constants.FIELD_END_TIME, endText);
        Validator.requireSelected(Constants.FIELD_ROOM, room);
        int capacity = Validator.requirePositiveNumber(Constants.FIELD_CAPACITY, capacityText);
        double fee = Validator.requireAmount(Constants.FIELD_FEE, feeText);
        ClassSession classSession = new ClassSession(id, instructorId, title, discipline, date,
                start, end, room, capacity, fee);
        if (classSession.isPast()) {
            throw new ValidationException(Constants.FIELD_DATE, Constants.MSG_CLASS_IN_PAST);
        }
        return classSession;
    }

    // EXTRA: class and room clash check - no instructor or room is in two classes at once
    private void checkNoClash(ClassSession newClass) throws SdamsException {
        for (ClassSession other : getAll()) {
            boolean sameClass = other.getId().equals(newClass.getId()); // an edited class can't clash with itself
            if (sameClass || other.getStatus() == ClassStatus.CANCELLED || !other.overlaps(newClass)) {
                continue;
            }
            if (other.getInstructorId().equals(newClass.getInstructorId())) {
                throw new ValidationException(Constants.FIELD_START_TIME, Constants.MSG_TIME_CLASH);
            }
            if (other.getRoom() == newClass.getRoom()) {
                throw new ValidationException(Constants.FIELD_ROOM, Constants.MSG_ROOM_CLASH);
            }
        }
    }

    // Cancelled and completed classes are history and can't change
    private void checkCanChange(ClassSession classSession) throws BusinessRuleException {
        if (classSession.getStatus() == ClassStatus.CANCELLED) {
            throw new BusinessRuleException(Constants.MSG_CLASS_ALREADY_CANCELLED);
        }
        if (classSession.getStatus() == ClassStatus.COMPLETED) {
            throw new BusinessRuleException(Constants.MSG_CLASS_COMPLETED);
        }
    }

    private boolean sameTime(ClassSession first, ClassSession second) {
        return first.getDate().equals(second.getDate()) && first.getStartTime().equals(second.getStartTime())
                && first.getEndTime().equals(second.getEndTime());
    }

    private ClassStatus seatStatus(int capacity, int bookedSeats) {
        if (bookedSeats >= capacity) {
            return ClassStatus.FULL;
        }
        return ClassStatus.OPEN;
    }
}
