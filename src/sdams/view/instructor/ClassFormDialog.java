package sdams.view.instructor;

import java.awt.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.enums.ClassTitle;
import sdams.model.enums.Discipline;
import sdams.model.enums.Room;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.view.common.BaseFormDialog;
import sdams.view.common.DateTimeSpinner;

/**
 * Instructor: add a class or edit one of their classes.
 *
 * @author Player J
 */
public class ClassFormDialog extends BaseFormDialog { // OOP: inheritance

    // A new class starts tomorrow evening, so the form never opens on a time in the past
    private static final LocalTime DEFAULT_START = LocalTime.of(18, 0);
    private static final LocalTime DEFAULT_END = LocalTime.of(19, 30);

    private final AppServices services;
    private final String instructorId;
    private final ClassSession existingClass; // null when adding
    private final JComboBox<Discipline> disciplineBox = new JComboBox<>(Discipline.values());
    private final JComboBox<ClassTitle> titleBox = new JComboBox<>();
    private final DateTimeSpinner dateSpinner = new DateTimeSpinner(DateTimeSpinner.DATE);
    private final JComboBox<Room> roomBox = new JComboBox<>(Room.values());
    private final DateTimeSpinner startSpinner = new DateTimeSpinner(DateTimeSpinner.TIME);
    private final DateTimeSpinner endSpinner = new DateTimeSpinner(DateTimeSpinner.TIME);
    private final JTextField capacityField = new JTextField();
    private final JTextField feeField = new JTextField();

    /** existingClass is null for Add, or the class to edit. */
    public ClassFormDialog(Component parent, AppServices services, String instructorId,
            ClassSession existingClass) {
        super(parent, existingClass == null ? "Add Class" : "Edit Class");
        this.services = services;
        this.instructorId = instructorId;
        this.existingClass = existingClass;
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_DISCIPLINE, disciplineBox);
        addField(Constants.FIELD_TITLE, titleBox);
        addField(Constants.FIELD_DATE, dateSpinner);
        addField(Constants.FIELD_ROOM, roomBox);
        addField(Constants.FIELD_START_TIME, startSpinner);
        addField(Constants.FIELD_END_TIME, endSpinner);
        addField(Constants.FIELD_CAPACITY, capacityField);
        addField(Constants.FIELD_FEE, feeField);
        disciplineBox.addActionListener(e -> fillTitles());
        if (existingClass == null) {
            dateSpinner.setLocalDate(LocalDate.now().plusDays(1));
            startSpinner.setLocalTime(DEFAULT_START);
            endSpinner.setLocalTime(DEFAULT_END);
            fillTitles();
        } else {
            loadClass(existingClass);
        }
    }

    // Shows only the titles of the chosen discipline
    private void fillTitles() {
        titleBox.removeAllItems();
        for (ClassTitle title : ClassTitle.forDiscipline((Discipline) disciplineBox.getSelectedItem())) {
            titleBox.addItem(title);
        }
    }

    private void loadClass(ClassSession classSession) {
        disciplineBox.setSelectedItem(classSession.getDiscipline()); // also refills the titles
        titleBox.setSelectedItem(classSession.getTitle());
        dateSpinner.setLocalDate(classSession.getDate());
        startSpinner.setLocalTime(classSession.getStartTime());
        endSpinner.setLocalTime(classSession.getEndTime());
        roomBox.setSelectedItem(classSession.getRoom());
        capacityField.setText(String.valueOf(classSession.getCapacity()));
        feeField.setText(MoneyUtil.formatAmount(classSession.getFee()));
    }

    // OOP: polymorphism (overriding) - this dialog saves a class
    @Override
    protected void onSave() throws SdamsException {
        Discipline discipline = (Discipline) disciplineBox.getSelectedItem();
        ClassTitle title = (ClassTitle) titleBox.getSelectedItem();
        Room room = (Room) roomBox.getSelectedItem();
        // The pickers always hold valid values; the service still checks them like typed text
        String date = DateUtil.formatDate(dateSpinner.getLocalDate());
        String start = DateUtil.formatTime(startSpinner.getLocalTime());
        String end = DateUtil.formatTime(endSpinner.getLocalTime());
        if (existingClass == null) {
            services.getClassService().addClass(instructorId, title, discipline, date, start, end, room,
                    capacityField.getText(), feeField.getText());
        } else {
            // The class service doesn't read bookings, so we tell it how many seats are taken
            int bookedSeats = services.getBookingService().countActiveBookings(existingClass.getId());
            services.getClassService().updateClass(existingClass.getId(), instructorId, title, discipline,
                    date, start, end, room, capacityField.getText(), feeField.getText(), bookedSeats);
        }
    }
}
