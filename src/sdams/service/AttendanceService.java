package sdams.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.AttendanceSummary;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.enums.AttendanceStatus;
import sdams.model.enums.ClassStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;
import sdams.util.Validator;

/**
 * Stores class attendance in attendance.txt and builds the attendance report.
 *
 * @author Player C
 */
public class AttendanceService extends BaseService<AttendanceRecord> { // OOP: inheritance

    private static final int FIELD_COUNT = 7;

    // OOP: association - the report shows student names and class titles
    private final UserService userService;
    private final ClassService classService;

    /** Uses attendance.txt and the AT prefix. */
    public AttendanceService(FileHandler fileHandler, UserService userService, ClassService classService) {
        super(fileHandler, Constants.ATTENDANCE_FILE, Constants.ATTENDANCE_PREFIX);
        this.userService = userService;
        this.classService = classService;
    }

    @Override
    protected AttendanceRecord parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new AttendanceRecord(parts[0], parts[1], parts[2], parts[3],
                AttendanceStatus.valueOf(parts[4]), parts[5], DateUtil.parseDate(parts[6]));
    }

    /** Saves one booking's attendance. A booking has one record, so marking it again updates it. */
    public void markAttendance(Booking booking, ClassSession classSession, AttendanceStatus status,
            String officerId) throws SdamsException {
        Validator.requireSelected(Constants.FIELD_STATUS, status);
        checkCanTakeAttendance(classSession);
        if (!booking.isBooked()) {
            throw new BusinessRuleException(Constants.MSG_BOOKING_CANCELLED);
        }
        AttendanceRecord record = findByBooking(booking.getId());
        if (record == null) {
            add(new AttendanceRecord(nextId(), booking.getId(), classSession.getId(), booking.getStudentId(),
                    status, officerId));
        } else {
            changeStatus(record, status, officerId);
        }
    }

    /** Corrects the status of an existing record. */
    public void updateStatus(String recordId, AttendanceStatus status, String officerId) throws SdamsException {
        Validator.requireSelected(Constants.FIELD_STATUS, status);
        changeStatus(findById(recordId), status, officerId);
    }

    /** Returns the record of a booking, or null if attendance wasn't taken yet. */
    public AttendanceRecord findByBooking(String bookingId) throws SdamsException {
        for (AttendanceRecord record : getAll()) {
            if (record.getBookingId().equals(bookingId)) {
                return record;
            }
        }
        return null;
    }

    /** Returns true if the student was PRESENT or LATE for the class. */
    public boolean hasAttended(String studentId, String classId) throws SdamsException {
        for (AttendanceRecord record : getAll()) {
            if (record.getStudentId().equals(studentId) && record.getClassId().equals(classId)
                    && record.isAttended()) {
                return true;
            }
        }
        return false;
    }

    /** Returns every attendance record of one student. */
    public List<AttendanceRecord> getByStudent(String studentId) throws SdamsException {
        List<AttendanceRecord> results = new ArrayList<>();
        for (AttendanceRecord record : getAll()) {
            if (record.getStudentId().equals(studentId)) {
                results.add(record);
            }
        }
        return results;
    }

    /** Returns the totals for each student. */
    public List<AttendanceSummary> getTotalsByStudent() throws SdamsException {
        return summarise(true);
    }

    /** Returns the totals for each class. */
    public List<AttendanceSummary> getTotalsByClass() throws SdamsException {
        return summarise(false);
    }

    // Groups the records by student ID or by class ID and counts each status
    private List<AttendanceSummary> summarise(boolean byStudent) throws SdamsException {
        Map<String, AttendanceSummary> totals = new LinkedHashMap<>(); // OOP: collections
        for (AttendanceRecord record : getAll()) {
            String key = record.getClassId();
            if (byStudent) {
                key = record.getStudentId();
            }
            if (!totals.containsKey(key)) {
                totals.put(key, new AttendanceSummary(key, getGroupName(key, byStudent)));
            }
            totals.get(key).add(record.getStatus());
        }
        return new ArrayList<>(totals.values());
    }

    private String getGroupName(String key, boolean byStudent) throws SdamsException {
        if (byStudent) {
            return userService.getName(key);
        }
        return classService.getTitle(key);
    }

    // Only once the class has started: from then on its bookings can't be cancelled or moved
    private void checkCanTakeAttendance(ClassSession classSession) throws BusinessRuleException {
        if (classSession.getStatus() == ClassStatus.CANCELLED) {
            throw new BusinessRuleException(Constants.MSG_CLASS_CANCELLED);
        }
        if (!classSession.isPast()) {
            throw new BusinessRuleException(Constants.MSG_ATTENDANCE_TOO_EARLY);
        }
    }

    private void changeStatus(AttendanceRecord record, AttendanceStatus status, String officerId)
            throws SdamsException {
        record.setStatus(status);
        record.setMarkedBy(officerId);
        record.setDate(LocalDate.now());
        update(record);
    }
}
