package sdams.view.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/**
 * Swing's built-in date/time picker: a box with up and down arrows that only holds valid values.
 * Use DATE for a day (dd/MM/yyyy) or TIME for a time of day (HH:mm).
 *
 * @author Player H
 */
public class DateTimeSpinner extends JSpinner { // OOP: inheritance - a JSpinner that works with java.time

    /** Pattern for a date picker. */
    public static final String DATE = "dd/MM/yyyy";
    /** Pattern for a time picker (24-hour). */
    public static final String TIME = "HH:mm";

    /** Creates a picker showing now, in the given pattern. */
    public DateTimeSpinner(String pattern) {
        super(new SpinnerDateModel());
        setEditor(new JSpinner.DateEditor(this, pattern));
    }

    /** Returns the chosen day. */
    public LocalDate getLocalDate() {
        return toLocalDateTime().toLocalDate();
    }

    /** Returns the chosen time, without seconds. */
    public LocalTime getLocalTime() {
        return toLocalDateTime().toLocalTime().withSecond(0).withNano(0);
    }

    /** Shows the given day. */
    public void setLocalDate(LocalDate date) {
        setLocalDateTime(date.atStartOfDay());
    }

    /** Shows the given time. */
    public void setLocalTime(LocalTime time) {
        setLocalDateTime(LocalDate.now().atTime(time));
    }

    // The spinner works with the old java.util.Date, so convert through the computer's time zone
    private LocalDateTime toLocalDateTime() {
        Date date = (Date) getValue();
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    private void setLocalDateTime(LocalDateTime dateTime) {
        setValue(Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant()));
    }
}
