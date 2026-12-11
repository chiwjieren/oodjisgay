package sdams.model;

import sdams.model.enums.AttendanceStatus;
import sdams.model.interfaces.Reportable;
import sdams.util.Constants;

/**
 * Attendance totals for one student or one class, used by the attendance report.
 * Attended counts PRESENT and LATE, the same rule used for rating.
 *
 * @author Player C
 */
public class AttendanceSummary implements Reportable { // OOP: interface - it can be exported to CSV


    private final String key;
    private final String name;
    private int present;
    private int absent;
    private int late;

    /** Starts with all totals at 0. key is the student or class ID; name is shown. */
    public AttendanceSummary(String key, String name) {
        this.key = key;
        this.name = name;
    }

    /** Counts one more record. */
    public void add(AttendanceStatus status) {
        switch (status) {
            case PRESENT:
                present++;
                break;
            case ABSENT:
                absent++;
                break;
            case LATE:
                late++;
                break;
            default:
                break;
        }
    }

    // OOP: overriding - the CSV line for this summary
    @Override
    public String[] toReportRow() {
        return new String[] {name, String.valueOf(getAttended()), String.valueOf(absent), String.valueOf(late),
            getAttendancePercent() + Constants.PERCENT_SIGN};
    }

    /** Returns attended / all records as a whole percent, e.g. 67. */
    public int getAttendancePercent() {
        int total = present + absent + late;
        if (total == 0) {
            return 0;
        }
        return getAttended() * Constants.PERCENT / total;
    }

    // EXTRA: low-attendance warning - (PRESENT + LATE) / total under Constants.LOW_ATTENDANCE_PERCENT (80%)
    /** Returns true if the attendance rate is under Constants.LOW_ATTENDANCE_PERCENT. */
    public boolean isLowAttendance() {
        return getAttendancePercent() < Constants.LOW_ATTENDANCE_PERCENT;
    }

    /** Returns the student's name or the class title. */
    public String getName() {
        return name;
    }

    /** Returns the student or class ID. */
    public String getKey() {
        return key;
    }

    /** Returns how many times the student came (PRESENT or LATE). */
    public int getAttended() {
        return present + late;
    }

    /** Returns how many times the student was absent. */
    public int getAbsent() {
        return absent;
    }

    /** Returns how many times the student was late. */
    public int getLate() {
        return late;
    }
}
