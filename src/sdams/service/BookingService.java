package sdams.service;

import java.util.List;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.enums.BookingStatus;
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
        int count = 0;
        for (Booking booking : getAll()) {
            if (booking.getClassId().equals(classId) && booking.isBooked()) {
                count++;
            }
        }
        return count;
    }

    /** Cancels a class, cancels its bookings and refunds their payments. */
    public void cancelClass(String classId) throws SdamsException {
        classService.markCancelled(classId);
        List<Booking> bookings = getAll();
        for (Booking booking : bookings) {
            if (booking.getClassId().equals(classId) && booking.isBooked()) {
                booking.setStatus(BookingStatus.CANCELLED);
                paymentService.refundForBooking(booking.getId());
            }
        }
        saveAll(bookings);
    }
}
