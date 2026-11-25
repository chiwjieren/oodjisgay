package sdams.model;

import sdams.model.enums.AttendanceStatus;

/**
 * Attendance totals for one student or one class, used by the attendance report.
 * Attended counts PRESENT and LATE, the same rule used for rating.
 *
 * @author Player C
 */
public class AttendanceSummary {

    private final String name;
    private int present;
    private int absent;
    private int late;

    /** Starts with all totals at 0. name is the student's name or the class title. */
    public AttendanceSummary(String name) {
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

    /** Returns the student's name or the class title. */
    public String getName() {
        return name;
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
