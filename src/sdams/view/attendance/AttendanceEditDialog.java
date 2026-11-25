package sdams.view.attendance;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.enums.AttendanceStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.view.common.BaseFormDialog;

/**
 * Attendance Officer: correct the status of one attendance record.
 *
 * @author Player C
 */
public class AttendanceEditDialog extends BaseFormDialog { // OOP: inheritance

    private final AppServices services;
    private final AttendanceRecord record;
    private final String officerId;
    private final String studentName;
    private final String classTitle;
    private final JComboBox<AttendanceStatus> statusBox = new JComboBox<>(AttendanceStatus.values());

    /** Opens for one record. The names are shown so the officer knows which record it is. */
    public AttendanceEditDialog(Component parent, AppServices services, AttendanceRecord record, String officerId,
            String studentName, String classTitle) {
        super(parent, "Edit Attendance");
        this.services = services;
        this.record = record;
        this.officerId = officerId;
        this.studentName = studentName;
        this.classTitle = classTitle;
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_STUDENT, new JLabel(studentName));
        addField(Constants.FIELD_CLASS, new JLabel(classTitle));
        addField(Constants.FIELD_STATUS, statusBox);
        statusBox.setSelectedItem(record.getStatus());
    }

    @Override
    protected void onSave() throws SdamsException {
        services.getAttendanceService().updateStatus(record.getId(), (AttendanceStatus) statusBox.getSelectedItem(),
                officerId);
    }
}
