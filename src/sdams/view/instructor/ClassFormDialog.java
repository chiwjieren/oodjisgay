package sdams.view.instructor;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.enums.Discipline;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.MoneyUtil;
import sdams.view.common.BaseFormDialog;

/**
 * Instructor: add a class or edit one of their classes.
 *
 * @author Player J
 */
public class ClassFormDialog extends BaseFormDialog { // OOP: inheritance

    private final AppServices services;
    private final String instructorId;
    private final ClassSession existingClass; // null when adding
    private final JTextField titleField = new JTextField();
    private final JComboBox<Discipline> disciplineBox = new JComboBox<>(Discipline.values());
    private final JTextField dateField = new JTextField();
    private final JTextField startField = new JTextField();
    private final JTextField endField = new JTextField();
    private final JTextField roomField = new JTextField();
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
        addField(Constants.FIELD_TITLE, titleField);
        addField(Constants.FIELD_DISCIPLINE, disciplineBox);
        addField(Constants.FIELD_DATE, dateField);
        addField(Constants.FIELD_ROOM, roomField);
        addField(Constants.FIELD_START_TIME, startField);
        addField(Constants.FIELD_END_TIME, endField);
        addField(Constants.FIELD_CAPACITY, capacityField);
        addField(Constants.FIELD_FEE, feeField);
        dateField.setToolTipText("dd/mm/yyyy");
        startField.setToolTipText("hh:mm (24-hour)");
        endField.setToolTipText("hh:mm (24-hour)");
        if (existingClass != null) {
            loadClass(existingClass);
        }
    }

    private void loadClass(ClassSession classSession) {
        titleField.setText(classSession.getTitle());
        disciplineBox.setSelectedItem(classSession.getDiscipline());
        dateField.setText(DateUtil.formatDate(classSession.getDate()));
        startField.setText(DateUtil.formatTime(classSession.getStartTime()));
        endField.setText(DateUtil.formatTime(classSession.getEndTime()));
        roomField.setText(classSession.getRoom());
        capacityField.setText(String.valueOf(classSession.getCapacity()));
        feeField.setText(MoneyUtil.formatAmount(classSession.getFee()));
    }

    // OOP: polymorphism (overriding) - this dialog saves a class
    @Override
    protected void onSave() throws SdamsException {
        Discipline discipline = (Discipline) disciplineBox.getSelectedItem();
        if (existingClass == null) {
            services.getClassService().addClass(instructorId, titleField.getText(), discipline,
                    dateField.getText(), startField.getText(), endField.getText(), roomField.getText(),
                    capacityField.getText(), feeField.getText());
        } else {
            // The class service doesn't read bookings, so we tell it how many seats are taken
            int bookedSeats = services.getBookingService().countActiveBookings(existingClass.getId());
            services.getClassService().updateClass(existingClass.getId(), instructorId, titleField.getText(),
                    discipline, dateField.getText(), startField.getText(), endField.getText(),
                    roomField.getText(), capacityField.getText(), feeField.getText(), bookedSeats);
        }
    }
}
