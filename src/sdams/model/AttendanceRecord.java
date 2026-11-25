package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.AttendanceStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * Present, absent or late for one booked student in one class.
 *
 * @author Player C
 */
public class AttendanceRecord extends BaseEntity { // OOP: inheritance

    private final String bookingId; // OOP: association by ID
    private final String classId;
    private final String studentId;
    private AttendanceStatus status;
    private String markedBy;
    private LocalDate date;

    // OOP: constructor overloading + this(...) - a new record is dated today
    /** Creates a new attendance record. */
    public AttendanceRecord(String id, String bookingId, String classId, String studentId,
            AttendanceStatus status, String markedBy) {
        this(id, bookingId, classId, studentId, status, markedBy, LocalDate.now());
    }

    /** Creates a record loaded from the file. */
    public AttendanceRecord(String id, String bookingId, String classId, String studentId,
            AttendanceStatus status, String markedBy, LocalDate date) {
        super(id);
        this.bookingId = bookingId;
        this.classId = classId;
        this.studentId = studentId;
        this.status = status;
        this.markedBy = markedBy;
        this.date = date;
    }

    /** Returns true for PRESENT or LATE. Only then can the student rate the class. */
    public boolean isAttended() {
        return status == AttendanceStatus.PRESENT || status == AttendanceStatus.LATE;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), bookingId, classId, studentId,
                status.name(), markedBy, DateUtil.formatDate(date));
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || classId.toLowerCase().contains(keyword)
                || studentId.toLowerCase().contains(keyword);
    }

    /** Returns the booking ID. */
    public String getBookingId() {
        return bookingId;
    }

    /** Returns the class ID. */
    public String getClassId() {
        return classId;
    }

    /** Returns the student's user ID. */
    public String getStudentId() {
        return studentId;
    }

    /** Returns the status. */
    public AttendanceStatus getStatus() {
        return status;
    }

    /** Sets the status. */
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    /** Returns the user ID of the officer who marked it. */
    public String getMarkedBy() {
        return markedBy;
    }

    /** Sets who marked it. */
    public void setMarkedBy(String markedBy) {
        this.markedBy = markedBy;
    }

    /** Returns the date it was marked. */
    public LocalDate getDate() {
        return date;
    }

    /** Sets the date it was marked. */
    public void setDate(LocalDate date) {
        this.date = date;
    }
}
