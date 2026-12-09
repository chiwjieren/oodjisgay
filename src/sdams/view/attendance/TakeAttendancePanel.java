package sdams.view.attendance;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.enums.AttendanceStatus;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.view.common.AcademyTable;
import sdams.view.common.DateTimeSpinner;
import sdams.view.common.Refreshable;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Attendance Officer: mark each booked student of a class present, absent or late.
 *
 * @author Player C
 */
public class TakeAttendancePanel extends JPanel implements Refreshable { // OOP: interface

    private static final String[] COLUMNS = {"Student ID", "Student", "Booking ID", "Attendance"};
    private static final int STATUS_COLUMN = 3;

    private final AppServices services;
    private final String officerId;
    private final DateTimeSpinner dateSpinner = new DateTimeSpinner(DateTimeSpinner.DATE); // starts at today
    private final JComboBox<ClassSession> classBox = new JComboBox<>();
    private final DefaultTableModel tableModel;
    private final JTable table;
    // The bookings shown in the table, in the same order as the rows
    private final List<Booking> bookings = new ArrayList<>();

    /** Builds the screen for one officer. */
    public TakeAttendancePanel(AppServices services, String officerId) {
        super(new BorderLayout(0, Theme.GAP));
        this.services = services;
        this.officerId = officerId;
        UiHelper.pagePadding(this);

        // Only the Attendance column can be changed
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == STATUS_COLUMN;
            }
        };
        // No click-to-sort here: row numbers must match the bookings list when saving
        table = new AcademyTable(tableModel);
        JComboBox<AttendanceStatus> statusEditor = new JComboBox<>(AttendanceStatus.values());
        table.getColumnModel().getColumn(STATUS_COLUMN).setCellEditor(new DefaultCellEditor(statusEditor));

        JPanel top = new JPanel(new BorderLayout(0, Theme.GAP));
        top.setOpaque(false);
        top.add(UiHelper.title("Take Attendance"), BorderLayout.NORTH);
        top.add(buildChooser(), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
    }

    private JPanel buildChooser() {
        JPanel chooser = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        chooser.setOpaque(false);
        UiHelper.alignLeft(chooser);
        // Pick the day first, then one of that day's classes
        classBox.setPreferredSize(new Dimension(Theme.CHOOSER_WIDTH, Theme.FIELD_HEIGHT));
        chooser.add(labelled(Constants.FIELD_DATE, dateSpinner));
        chooser.add(labelled(Constants.FIELD_CLASS, classBox));
        dateSpinner.addChangeListener(e -> loadClasses());
        classBox.addActionListener(e -> loadStudents());
        return chooser;
    }

    private JPanel labelled(String label, JComponent field) {
        JPanel block = new JPanel(new BorderLayout(0, Theme.SMALL_GAP));
        block.setOpaque(false);
        block.add(UiHelper.fieldLabel(label), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    private JPanel buildButtons() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        buttons.setOpaque(false);
        UiHelper.alignLeft(buttons);
        JButton saveButton = Theme.primaryButton("Save attendance");
        JButton resetButton = Theme.plainButton("Reset");
        saveButton.addActionListener(e -> saveAttendance());
        resetButton.addActionListener(e -> loadStudents()); // reloads the saved values
        buttons.add(saveButton);
        buttons.add(resetButton);
        bar.add(buttons, BorderLayout.WEST);
        return bar;
    }

    /** Reloads the list of classes. Called each time the screen is shown. */
    @Override
    public void refresh() {
        loadClasses();
    }

    // Lists the chosen day's classes that have started and weren't cancelled
    private void loadClasses() {
        classBox.removeAllItems();
        try {
            LocalDate date = dateSpinner.getLocalDate();
            for (ClassSession classSession : services.getClassService().getClassesForAttendance(date)) {
                classBox.addItem(classSession);
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
        classBox.setSelectedIndex(-1);
        loadStudents();
    }

    // Lists the booked students of the chosen class with their saved status (PRESENT if not taken yet)
    private void loadStudents() {
        tableModel.setRowCount(0);
        bookings.clear();
        ClassSession classSession = (ClassSession) classBox.getSelectedItem();
        if (classSession == null) {
            return;
        }
        try {
            for (Booking booking : services.getBookingService().getActiveByClass(classSession.getId())) {
                AttendanceRecord record = services.getAttendanceService().findByBooking(booking.getId());
                AttendanceStatus status = AttendanceStatus.PRESENT;
                if (record != null) {
                    status = record.getStatus();
                }
                bookings.add(booking);
                tableModel.addRow(new Object[] {booking.getStudentId(),
                    services.getUserService().getName(booking.getStudentId()), booking.getId(), status});
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    private void saveAttendance() {
        ClassSession classSession = (ClassSession) classBox.getSelectedItem();
        if (classSession == null) {
            UiHelper.showError(this, Constants.MSG_CHOOSE);
            return;
        }
        if (bookings.isEmpty()) {
            UiHelper.showError(this, Constants.MSG_NO_BOOKINGS);
            return;
        }
        // Finish a change the officer is still making in a combo box
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        try {
            for (int row = 0; row < bookings.size(); row++) {
                AttendanceStatus status = (AttendanceStatus) tableModel.getValueAt(row, STATUS_COLUMN);
                services.getAttendanceService().markAttendance(bookings.get(row), classSession, status, officerId);
            }
            UiHelper.showInfo(this, Constants.MSG_ATTENDANCE_SAVED);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
