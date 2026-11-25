package sdams.service;

import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.enums.AttendanceStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

/**
 * Stores class attendance in attendance.txt.
 *
 * @author Player C
 */
public class AttendanceService extends BaseService<AttendanceRecord> { // OOP: inheritance

    private static final int FIELD_COUNT = 7;

    /** Uses attendance.txt and the AT prefix. */
    public AttendanceService(FileHandler fileHandler) {
        super(fileHandler, Constants.ATTENDANCE_FILE, Constants.ATTENDANCE_PREFIX);
    }

    @Override
    protected AttendanceRecord parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new AttendanceRecord(parts[0], parts[1], parts[2], parts[3],
                AttendanceStatus.valueOf(parts[4]), parts[5], DateUtil.parseDate(parts[6]));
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
}
