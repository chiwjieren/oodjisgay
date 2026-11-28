package sdams.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import sdams.exception.ValidationException;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.ClassTitle;
import sdams.model.enums.Discipline;
import sdams.model.enums.Room;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;

/**
 * One scheduled class, created by an instructor.
 *
 * @author Player J
 */
public class ClassSession extends BaseEntity { // OOP: inheritance

    // OOP: encapsulation - fields in the same order as classes.txt
    private String instructorId; // OOP: association by ID - links to an Instructor
    private ClassTitle title;
    private Discipline discipline;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Room room;
    private int capacity;
    private double fee;
    private ClassStatus status;

    // OOP: constructor overloading + this(...) - a new class always starts OPEN
    /** Creates a new class. The times, capacity and fee are checked by their setters. */
    public ClassSession(String id, String instructorId, ClassTitle title, Discipline discipline,
            LocalDate date, LocalTime startTime, LocalTime endTime, Room room, int capacity, double fee)
            throws ValidationException {
        this(id, instructorId, title, discipline, date, startTime, endTime, room, capacity, fee,
                ClassStatus.OPEN);
        // OOP: encapsulation - new data goes through the validating setters
        setTimes(startTime, endTime);
        setCapacity(capacity);
        setFee(fee);
    }

    /** Creates a class loaded from the file. */
    public ClassSession(String id, String instructorId, ClassTitle title, Discipline discipline,
            LocalDate date, LocalTime startTime, LocalTime endTime, Room room, int capacity,
            double fee, ClassStatus status) {
        super(id);
        this.instructorId = instructorId;
        this.title = title;
        this.discipline = discipline;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.capacity = capacity;
        this.fee = fee;
        this.status = status;
    }

    /** Returns true once the class has started. */
    public boolean isPast() {
        return LocalDateTime.of(date, startTime).isBefore(LocalDateTime.now());
    }

    /** Returns true while the class can still be booked or changed (OPEN or FULL). */
    public boolean isOpenOrFull() {
        return status == ClassStatus.OPEN || status == ClassStatus.FULL;
    }

    /** Returns true if both classes are on the same day and their times cross. */
    public boolean overlaps(ClassSession other) {
        return date.equals(other.date)
                && startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    /** Returns the time range, e.g. 18:00 - 19:30. */
    public String getTimeText() {
        return DateUtil.formatTime(startTime) + " - " + DateUtil.formatTime(endTime);
    }

    /** Returns the seats text, e.g. 3 / 10, for the number of students booked. */
    public String getSeatsText(int bookedSeats) {
        return bookedSeats + " / " + capacity;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), instructorId, title.name(), discipline.name(),
                DateUtil.formatDate(date), DateUtil.formatTime(startTime), DateUtil.formatTime(endTime),
                room.name(), String.valueOf(capacity), MoneyUtil.formatAmount(fee), status.name());
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || title.getDisplayName().toLowerCase().contains(keyword)
                || discipline.getDisplayName().toLowerCase().contains(keyword)
                || room.getDisplayName().toLowerCase().contains(keyword);
    }

    // OOP: overriding toString - combo boxes show the title, date and time
    @Override
    public String toString() {
        return title.getDisplayName() + " - " + DateUtil.formatDate(date) + " " + getTimeText();
    }

    /** Returns the instructor's user ID. */
    public String getInstructorId() {
        return instructorId;
    }

    /** Returns the title. */
    public ClassTitle getTitle() {
        return title;
    }

    /** Sets the title. */
    public void setTitle(ClassTitle title) {
        this.title = title;
    }

    /** Returns the discipline. */
    public Discipline getDiscipline() {
        return discipline;
    }

    /** Sets the discipline. */
    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    /** Returns the date. */
    public LocalDate getDate() {
        return date;
    }

    /** Sets the date. */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /** Returns the start time. */
    public LocalTime getStartTime() {
        return startTime;
    }

    /** Returns the end time. */
    public LocalTime getEndTime() {
        return endTime;
    }

    /** Sets both times. The end must be after the start. */
    public void setTimes(LocalTime startTime, LocalTime endTime) throws ValidationException {
        if (!endTime.isAfter(startTime)) {
            throw new ValidationException(Constants.FIELD_END_TIME, Constants.MSG_END_TIME);
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /** Returns the room. */
    public Room getRoom() {
        return room;
    }

    /** Sets the room. */
    public void setRoom(Room room) {
        this.room = room;
    }

    /** Returns the capacity. */
    public int getCapacity() {
        return capacity;
    }

    /** Sets the capacity. It must be above 0. */
    public void setCapacity(int capacity) throws ValidationException {
        if (capacity <= 0) {
            throw new ValidationException(Constants.FIELD_CAPACITY, Constants.MSG_POSITIVE_NUMBER);
        }
        this.capacity = capacity;
    }

    /** Returns the fee. */
    public double getFee() {
        return fee;
    }

    /** Sets the fee. It can't be negative. */
    public void setFee(double fee) throws ValidationException {
        if (fee < 0) {
            throw new ValidationException(Constants.FIELD_FEE, Constants.MSG_AMOUNT);
        }
        this.fee = fee;
    }

    /** Returns the status. */
    public ClassStatus getStatus() {
        return status;
    }

    /** Sets the status. */
    public void setStatus(ClassStatus status) {
        this.status = status;
    }
}
