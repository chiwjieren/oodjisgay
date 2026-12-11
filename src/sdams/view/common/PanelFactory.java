package sdams.view.common;

import javax.swing.JPanel;
import sdams.model.User;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;
import sdams.view.admin.AdminDashboard;
import sdams.view.admin.PaymentRecordsPanel;
import sdams.view.attendance.AttendanceDashboard;
import sdams.view.attendance.AttendanceRecordsPanel;
import sdams.view.attendance.AttendanceReportPanel;
import sdams.view.attendance.TakeAttendancePanel;
import sdams.view.admin.StaffPanel;
import sdams.view.admin.StudentsPanel;
import sdams.view.facilities.EquipmentPanel;
import sdams.view.facilities.FacilitiesDashboard;
import sdams.view.facilities.ManageProblemsPanel;
import sdams.view.facilities.StockReportPanel;
import sdams.view.instructor.InstructorDashboard;
import sdams.view.instructor.InstructorProblemsPanel;
import sdams.view.instructor.MyClassesPanel;
import sdams.view.instructor.MyRatingsPanel;
import sdams.view.manager.AdministratorsPanel;
import sdams.view.manager.ManagerDashboard;
import sdams.view.manager.RevenueReportPanel;
import sdams.view.manager.StaffReportPanel;
import sdams.view.student.BookClassesPanel;
import sdams.view.student.MyAttendancePanel;
import sdams.view.student.MyBookingsPanel;
import sdams.view.student.StudentDashboard;
import sdams.view.student.PaymentsPanel;
import sdams.view.student.RateInstructorPanel;

/**
 * Creates the screen for each sidebar item.
 *
 * @author Player H
 */
public class PanelFactory {

    private final AppServices services;
    private final User user;

    /** Remembers the services and the logged-in user for the screens. */
    public PanelFactory(AppServices services, User user) {
        this.services = services;
        this.user = user;
    }

    /** Returns the screen for a menu item. */
    public JPanel createPanel(MenuItem item) {
        switch (item) {
            case DASHBOARD:
                return createDashboard();
            case MY_PROFILE:
                return new ProfilePanel(services, user);
            case STAFF:
                return new StaffPanel(services.getUserService());
            case STUDENTS:
                return new StudentsPanel(services.getUserService());
            case PAYMENT_RECORDS:
                return new PaymentRecordsPanel(services);
            case MY_CLASSES:
                return new MyClassesPanel(services, user.getId());
            case REPORT_PROBLEMS:
                return new InstructorProblemsPanel(services.getFacilityProblemService(), user.getId());
            case MY_RATINGS:
                return new MyRatingsPanel(services, user.getId());
            case BOOK_CLASSES:
                return new BookClassesPanel(services, user.getId());
            case MY_BOOKINGS:
                return new MyBookingsPanel(services, user.getId());
            case MY_ATTENDANCE:
                return new MyAttendancePanel(services, user.getId());
            case PAYMENTS:
                return new PaymentsPanel(services, user.getId());
            case RATE_INSTRUCTOR:
                return new RateInstructorPanel(services, user.getId());
            case TAKE_ATTENDANCE:
                return new TakeAttendancePanel(services, user.getId());
            case ATTENDANCE_RECORDS:
                return new AttendanceRecordsPanel(services, user.getId());
            case ATTENDANCE_REPORT:
                return new AttendanceReportPanel(services.getAttendanceService(), services.getUserService());
            case EQUIPMENT_INVENTORY:
                return new EquipmentPanel(services.getEquipmentService());
            case MANAGE_PROBLEMS:
                return new ManageProblemsPanel(services);
            case STOCK_REPORT:
                return new StockReportPanel(services.getEquipmentService());
            case ADMINISTRATORS:
                return new AdministratorsPanel(services.getUserService());
            case STAFF_REPORT:
                return new StaffReportPanel(services);
            case REVENUE_REPORT:
                return new RevenueReportPanel(services.getReportService());
            default:
                // Every menu item has a case above, so this only happens if a new item is added
                throw new IllegalArgumentException("No screen for " + item);
        }
    }

    // Picks the dashboard subclass for the role; each one fills in loadSummary() differently
    private JPanel createDashboard() {
        switch (user.getRole()) {
            case MANAGER:
                return new ManagerDashboard(services);
            case ADMIN:
                return new AdminDashboard(services);
            case INSTRUCTOR:
                return new InstructorDashboard(services, user.getId());
            case STUDENT:
                return new StudentDashboard(services, user.getId());
            case FACILITIES:
                return new FacilitiesDashboard(services);
            case ATTENDANCE:
                return new AttendanceDashboard(services);
            default:
                throw new IllegalArgumentException("No dashboard for " + user.getRole());
        }
    }
}
