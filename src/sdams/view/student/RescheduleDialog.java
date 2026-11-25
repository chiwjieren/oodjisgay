package sdams.view.student;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.Validator;
import sdams.view.common.BaseFormDialog;

/**
 * Student: move a booking to another open class of the same discipline.
 *
 * @author Player C
 */
public class RescheduleDialog extends BaseFormDialog { // OOP: inheritance

    private final AppServices services;
    private final Booking booking;
    private final ClassSession currentClass;
    private final JComboBox<ClassSession> newClassBox = new JComboBox<>();

    /** Loads the classes the booking can move to. */
    public RescheduleDialog(Component parent, AppServices services, Booking booking, ClassSession currentClass)
            throws SdamsException {
        super(parent, "Reschedule Booking");
        this.services = services;
        this.booking = booking;
        this.currentClass = currentClass;
        for (ClassSession choice : services.getClassService().getRescheduleChoices(currentClass)) {
            newClassBox.addItem(choice); // OOP: the combo shows ClassSession.toString()
        }
        newClassBox.setSelectedIndex(-1);
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_CURRENT_CLASS, new JLabel(currentClass.toString()));
        addField(Constants.FIELD_NEW_CLASS, newClassBox);
        newClassBox.setToolTipText("Only open classes of the same discipline are listed.");
    }

    @Override
    protected void onSave() throws SdamsException {
        ClassSession newClass = (ClassSession) newClassBox.getSelectedItem();
        Validator.requireSelected(Constants.FIELD_NEW_CLASS, newClass);
        services.getBookingService().reschedule(booking.getId(), booking.getStudentId(), newClass.getId());
    }
}
