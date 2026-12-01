package sdams.service;

import sdams.util.FileHandler;

/**
 * Creates every service once and hands them to the screens.
 *
 * @author Player H
 */
public class AppServices {

    // OOP: composition - the app's services live here
    private final UserService userService;
    private final AuthService authService;
    private final ClassService classService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final RatingService ratingService;
    private final AttendanceService attendanceService;
    private final EquipmentService equipmentService;
    private final FacilityProblemService facilityProblemService;
    private final ReportService reportService;

    /** Creates all services with one shared FileHandler. */
    public AppServices(FileHandler fileHandler) {
        classService = new ClassService(fileHandler);
        paymentService = new PaymentService(fileHandler);
        bookingService = new BookingService(fileHandler, classService, paymentService);
        userService = new UserService(fileHandler, classService, bookingService);
        authService = new AuthService(userService);
        attendanceService = new AttendanceService(fileHandler, userService, classService);
        ratingService = new RatingService(fileHandler, classService, attendanceService);
        equipmentService = new EquipmentService(fileHandler);
        facilityProblemService = new FacilityProblemService(fileHandler);
        reportService = new ReportService(paymentService, bookingService, classService);
    }

    /** Returns the user service. */
    public UserService getUserService() {
        return userService;
    }

    /** Returns the auth service. */
    public AuthService getAuthService() {
        return authService;
    }

    /** Returns the class service. */
    public ClassService getClassService() {
        return classService;
    }

    /** Returns the booking service. */
    public BookingService getBookingService() {
        return bookingService;
    }

    /** Returns the payment service. */
    public PaymentService getPaymentService() {
        return paymentService;
    }

    /** Returns the rating service. */
    public RatingService getRatingService() {
        return ratingService;
    }

    /** Returns the attendance service. */
    public AttendanceService getAttendanceService() {
        return attendanceService;
    }

    /** Returns the equipment service. */
    public EquipmentService getEquipmentService() {
        return equipmentService;
    }

    /** Returns the facility problem service. */
    public FacilityProblemService getFacilityProblemService() {
        return facilityProblemService;
    }

    /** Returns the report service. */
    public ReportService getReportService() {
        return reportService;
    }
}
