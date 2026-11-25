package sdams.service;

import sdams.exception.FileFormatException;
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

    /** Uses bookings.txt and the BK prefix. */
    public BookingService(FileHandler fileHandler) {
        super(fileHandler, Constants.BOOKINGS_FILE, Constants.BOOKING_PREFIX);
    }

    @Override
    protected Booking parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new Booking(parts[0], parts[1], parts[2], DateUtil.parseDate(parts[3]),
                BookingStatus.valueOf(parts[4]));
    }
}
