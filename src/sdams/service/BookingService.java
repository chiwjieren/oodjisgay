package sdams.service;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.enums.BookingStatus;
import sdams.model.enums.PaymentMethod;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

/**
 * Books, reschedules and cancels classes in bookings.txt.
 *
 * @author Player C
 */
public class BookingService extends BaseService<Booking> { // OOP: inheritance

    private static final int FIELD_COUNT = 5;

    // OOP: association - bookings change class seats and payments
    private final ClassService classService;
    private final PaymentService paymentService;

    /** Uses bookings.txt and the BK prefix. */
    public BookingService(FileHandler fileHandler, ClassService classService, PaymentService paymentService) {
        super(fileHandler, Constants.BOOKINGS_FILE, Constants.BOOKING_PREFIX);
        this.classService = classService;
        this.paymentService = paymentService;
    }

    @Override
    protected Booking parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new Booking(parts[0], parts[1], parts[2], DateUtil.parseDate(parts[3]),
                BookingStatus.valueOf(parts[4]));
    }

    /** Returns how many active (BOOKED) bookings a class has. */
    public int countActiveBookings(String classId) throws SdamsException {
        return getActiveByClass(classId).size();
    }

    /** Returns every booking of one student. */
    public List<Booking> getByStudent(String studentId) throws SdamsException {
        List<Booking> results = new ArrayList<>();
        for (Booking booking : getAll()) {
            if (booking.getStudentId().equals(studentId)) {
                results.add(booking);
            }
        }
        return results;
    }

    /** Returns the title of the booking's class, or the booking ID if the booking is missing. */
    public String getClassTitle(String bookingId) throws SdamsException {
        Booking booking = findOrNull(bookingId);
        if (booking == null) {
            return bookingId;
        }
        return classService.getTitle(booking.getClassId());
    }

    /** Returns the active (BOOKED) bookings of one class. */
    public List<Booking> getActiveByClass(String classId) throws SdamsException {
        List<Booking> results = new ArrayList<>();
        for (Booking booking : getAll()) {
            if (booking.getClassId().equals(classId) && booking.isBooked()) {
                results.add(booking);
            }
        }
        return results;
    }

    /** Returns the student's active bookings that have no payment yet. */
    public List<Booking> getUnpaidBookings(String studentId) throws SdamsException {
        return keepUnpaid(getByStudent(studentId));
    }

    /** Returns every student's active bookings that have no payment yet. */
    public List<Booking> getAllUnpaidBookings() throws SdamsException {
        return keepUnpaid(getAll());
    }

    private List<Booking> keepUnpaid(List<Booking> bookings) throws SdamsException {
        List<Booking> results = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.isBooked() && !paymentService.isPaid(booking.getId())) {
                results.add(booking);
            }
        }
        return results;
    }

    /** Books a class for a student. The class becomes FULL when the last seat is taken. */
    public Booking bookClass(String studentId, String classId) throws SdamsException {
        ClassSession classSession = classService.findById(classId);
        checkNotAlreadyBooked(studentId, classId);
        checkCanBook(classSession);
        checkNoClash(studentId, classSession, null);
        Booking booking = new Booking(nextId(), studentId, classId);
        add(booking);
        classService.updateSeatStatus(classId, countActiveBookings(classId));
        return booking;
    }

    /** Moves a booking to another class of the same discipline. The booking ID and payment stay. */
    public void reschedule(String bookingId, String studentId, String newClassId) throws SdamsException {
        Booking booking = findChangeableBooking(bookingId, studentId);
        ClassSession oldClass = classService.findById(booking.getClassId());
        ClassSession newClass = classService.findById(newClassId);
        if (oldClass.getId().equals(newClassId)) {
            throw new BusinessRuleException(Constants.MSG_SAME_CLASS);
        }
        if (oldClass.getDiscipline() != newClass.getDiscipline()) {
            throw new BusinessRuleException(Constants.MSG_SAME_DISCIPLINE);
        }
        checkCanBook(newClass);
        checkNotAlreadyBooked(studentId, newClassId);
        checkNoClash(studentId, newClass, bookingId); // the booking being moved doesn't count
        booking.setClassId(newClassId);
        update(booking);
        // One seat frees up in the old class and one is taken in the new class
        classService.updateSeatStatus(oldClass.getId(), countActiveBookings(oldClass.getId()));
        classService.updateSeatStatus(newClassId, countActiveBookings(newClassId));
    }

    /** Cancels a student's booking and refunds its payment, if it was paid. */
    public void cancelBooking(String bookingId, String studentId) throws SdamsException {
        Booking booking = findChangeableBooking(bookingId, studentId);
        booking.setStatus(BookingStatus.CANCELLED);
        update(booking);
        paymentService.refundForBooking(bookingId);
        classService.updateSeatStatus(booking.getClassId(), countActiveBookings(booking.getClassId()));
    }

    /** Instructor: cancels their class, cancels its bookings and refunds their payments. */
    public void cancelClass(String classId, String instructorId) throws SdamsException {
        classService.findChangeableClass(classId, instructorId); // checks before anything is saved
        List<Booking> bookings = getAll();
        for (Booking booking : bookings) {
            if (booking.getClassId().equals(classId) && booking.isBooked()) {
                booking.setStatus(BookingStatus.CANCELLED);
                paymentService.refundForBooking(booking.getId());
            }
        }
        saveAll(bookings);
        // Marked last, so a class is never CANCELLED while its bookings are still active
        classService.markCancelled(classId);
    }

    /** Cancels a student's bookings for classes that haven't started, and refunds paid ones. */
    public void cancelUpcomingBookings(String studentId) throws SdamsException {
        List<Booking> bookings = getAll();
        List<String> changedClassIds = new ArrayList<>();
        for (Booking booking : bookings) {
            ClassSession classSession = classService.findOrNull(booking.getClassId());
            boolean upcoming = classSession != null && !classSession.isPast();
            if (booking.getStudentId().equals(studentId) && booking.isBooked() && upcoming) {
                booking.setStatus(BookingStatus.CANCELLED);
                paymentService.refundForBooking(booking.getId());
                changedClassIds.add(booking.getClassId());
            }
        }
        saveAll(bookings);
        // A full class gets a free seat again
        for (String classId : changedClassIds) {
            classService.updateSeatStatus(classId, countActiveBookings(classId));
        }
    }

    /** Student: pays the class fee for one of their active bookings. */
    public void payBooking(String bookingId, String studentId, PaymentMethod method) throws SdamsException {
        Booking booking = findOwnActiveBooking(bookingId, studentId);
        double fee = classService.findById(booking.getClassId()).getFee();
        paymentService.pay(booking, fee, method);
    }

    /** Returns the booking if it belongs to this student and is still BOOKED. */
    public Booking findOwnActiveBooking(String bookingId, String studentId) throws SdamsException {
        Booking booking = findById(bookingId);
        if (!booking.getStudentId().equals(studentId)) {
            throw new BusinessRuleException(Constants.MSG_NOT_YOUR_RECORD);
        }
        if (!booking.isBooked()) {
            throw new BusinessRuleException(Constants.MSG_BOOKING_CANCELLED);
        }
        return booking;
    }

    /** Returns the booking if it is the student's, still BOOKED, and its class hasn't started. */
    public Booking findChangeableBooking(String bookingId, String studentId) throws SdamsException {
        Booking booking = findOwnActiveBooking(bookingId, studentId);
        checkNotStarted(classService.findById(booking.getClassId()));
        return booking;
    }

    // Pack §7: a class can't be booked once it is full, cancelled or in the past
    private void checkCanBook(ClassSession classSession) throws BusinessRuleException {
        checkNotStarted(classSession);
        switch (classSession.getStatus()) {
            case FULL:
                throw new BusinessRuleException(Constants.MSG_CLASS_FULL);
            case CANCELLED:
                throw new BusinessRuleException(Constants.MSG_CLASS_CANCELLED);
            default:
                break;
        }
    }

    // EXTRA: overlapping booking check - a student can't be in two classes at once
    private void checkNoClash(String studentId, ClassSession newClass, String ignoreBookingId)
            throws SdamsException {
        for (Booking booking : getByStudent(studentId)) {
            if (!booking.isBooked() || booking.getId().equals(ignoreBookingId)) {
                continue;
            }
            ClassSession bookedClass = classService.findOrNull(booking.getClassId());
            if (bookedClass != null && bookedClass.overlaps(newClass)) {
                throw new BusinessRuleException(Constants.MSG_TIME_CLASH);
            }
        }
    }

    private void checkNotStarted(ClassSession classSession) throws BusinessRuleException {
        if (classSession.isPast()) {
            throw new BusinessRuleException(Constants.MSG_CLASS_STARTED);
        }
    }

    private void checkNotAlreadyBooked(String studentId, String classId) throws SdamsException {
        for (Booking booking : getByStudent(studentId)) {
            if (booking.getClassId().equals(classId) && booking.isBooked()) {
                throw new BusinessRuleException(Constants.MSG_ALREADY_BOOKED);
            }
        }
    }
}
