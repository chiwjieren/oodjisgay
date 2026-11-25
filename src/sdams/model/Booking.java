package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.BookingStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * A student's booking of one class. A reschedule changes the class ID.
 *
 * @author Player C
 */
public class Booking extends BaseEntity { // OOP: inheritance

    // OOP: association by ID - a booking links a Student and a ClassSession
    private final String studentId;
    private String classId;
    private LocalDate bookingDate;
    private BookingStatus status;

    // OOP: constructor overloading + this(...) - a new booking is dated today and BOOKED
    /** Creates a new booking. */
    public Booking(String id, String studentId, String classId) {
        this(id, studentId, classId, LocalDate.now(), BookingStatus.BOOKED);
    }

    /** Creates a booking loaded from the file. */
    public Booking(String id, String studentId, String classId, LocalDate bookingDate,
            BookingStatus status) {
        super(id);
        this.studentId = studentId;
        this.classId = classId;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    /** Returns true if the booking is still active. */
    public boolean isBooked() {
        return status == BookingStatus.BOOKED;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), studentId, classId,
                DateUtil.formatDate(bookingDate), status.name());
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || studentId.toLowerCase().contains(keyword)
                || classId.toLowerCase().contains(keyword);
    }

    /** Returns the student's user ID. */
    public String getStudentId() {
        return studentId;
    }

    /** Returns the class ID. */
    public String getClassId() {
        return classId;
    }

    /** Moves the booking to another class (reschedule). */
    public void setClassId(String classId) {
        this.classId = classId;
    }

    /** Returns the booking date. */
    public LocalDate getBookingDate() {
        return bookingDate;
    }

    /** Returns the status. */
    public BookingStatus getStatus() {
        return status;
    }

    /** Sets the status. */
    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
