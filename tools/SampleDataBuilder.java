import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.AttendanceRecord;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Equipment;
import sdams.model.FacilityProblem;
import sdams.model.Payment;
import sdams.model.Rating;
import sdams.model.User;
import sdams.model.UserFactory;
import sdams.model.enums.AttendanceStatus;
import sdams.model.enums.BookingStatus;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.ClassTitle;
import sdams.model.enums.EquipmentCategory;
import sdams.model.enums.EquipmentCondition;
import sdams.model.enums.Location;
import sdams.model.enums.PaymentMethod;
import sdams.model.enums.PaymentStatus;
import sdams.model.enums.ProblemCategory;
import sdams.model.enums.ProblemStatus;
import sdams.model.enums.Role;
import sdams.model.enums.Room;
import sdams.model.enums.UserStatus;
import sdams.util.Constants;
import sdams.util.FileHandler;
import sdams.util.PasswordHasher;

/**
 * Dev tool: rewrites the data folder with fresh sample data. Not part of the app.
 * Dates are relative to today, so past and future classes stay correct.
 * Run with reset-data.bat or reset-data.sh.
 *
 * @author Player H
 */
public class SampleDataBuilder {

    private static final String OFFICER_ID = "U014";
    private static final String FACILITIES_ID = "U013";

    private final FileHandler fileHandler = new FileHandler();
    private final LocalDate today = LocalDate.now();
    private final List<String> userLines = new ArrayList<>();
    private final List<String> classLines = new ArrayList<>();
    private final List<String> bookingLines = new ArrayList<>();
    private final List<String> paymentLines = new ArrayList<>();
    private final List<String> ratingLines = new ArrayList<>();
    private final List<String> attendanceLines = new ArrayList<>();
    private final List<String> equipmentLines = new ArrayList<>();
    private final List<String> problemLines = new ArrayList<>();

    /** Entry point. */
    public static void main(String[] args) throws SdamsException {
        new SampleDataBuilder().build();
        System.out.println("Sample data written to the " + Constants.DATA_FOLDER + " folder.");
    }

    private void build() throws SdamsException {
        addUsers();
        addClasses();
        addBookingsAndPayments();
        addAttendanceAndRatings();
        addEquipment();
        addProblems();
        fileHandler.writeAllLines(Constants.USERS_FILE, userLines);
        fileHandler.writeAllLines(Constants.CLASSES_FILE, classLines);
        fileHandler.writeAllLines(Constants.BOOKINGS_FILE, bookingLines);
        fileHandler.writeAllLines(Constants.PAYMENTS_FILE, paymentLines);
        fileHandler.writeAllLines(Constants.RATINGS_FILE, ratingLines);
        fileHandler.writeAllLines(Constants.ATTENDANCE_FILE, attendanceLines);
        fileHandler.writeAllLines(Constants.EQUIPMENT_FILE, equipmentLines);
        fileHandler.writeAllLines(Constants.PROBLEMS_FILE, problemLines);
    }

    // Plain passwords are listed in the README
    private void addUsers() {
        addUser(Role.MANAGER, "U001", "manager", "manager123", "Nadia Rahman", "0123456701", UserStatus.ACTIVE, "");
        addUser(Role.ADMIN, "U002", "admin", "admin123", "Daniel Tan", "0123456702", UserStatus.ACTIVE, "");
        addUser(Role.ADMIN, "U003", "admin.siti", "admin123", "Siti Aminah", "0123456703", UserStatus.INACTIVE, "");
        addUser(Role.INSTRUCTOR, "U004", "kenji", "instructor123", "Kenji Sato", "0123456704", UserStatus.ACTIVE, "KARATE");
        addUser(Role.INSTRUCTOR, "U005", "maria", "instructor123", "Maria Lopez", "0123456705", UserStatus.ACTIVE, "JUDO");
        addUser(Role.INSTRUCTOR, "U006", "minho", "instructor123", "Min-ho Park", "0123456706", UserStatus.ACTIVE, "TAEKWONDO");
        addUser(Role.INSTRUCTOR, "U007", "ryan", "instructor123", "Ryan Cole", "0123456707", UserStatus.INACTIVE, "MMA");
        addUser(Role.STUDENT, "U008", "alif", "student123", "Alif Hakim", "0123456708", UserStatus.ACTIVE, "WHITE");
        addUser(Role.STUDENT, "U009", "meiling", "student123", "Mei Ling Wong", "0123456709", UserStatus.ACTIVE, "YELLOW");
        addUser(Role.STUDENT, "U010", "ravi", "student123", "Ravi Kumar", "0123456710", UserStatus.ACTIVE, "GREEN");
        addUser(Role.STUDENT, "U011", "sarah", "student123", "Sarah Lim", "0123456711", UserStatus.ACTIVE, "BLUE");
        addUser(Role.STUDENT, "U012", "jason", "student123", "Jason Ng", "0123456712", UserStatus.INACTIVE, "WHITE");
        addUser(Role.FACILITIES, FACILITIES_ID, "facilities", "facilities123", "Farid Ismail", "0123456713", UserStatus.ACTIVE, "");
        addUser(Role.ATTENDANCE, OFFICER_ID, "attendance", "attendance123", "Grace Lee", "0123456714", UserStatus.ACTIVE, "");
        addUser(Role.INSTRUCTOR, "U015", "kelwintan", "instructor67", "Kelwin Tan", "0123456715", UserStatus.ACTIVE, "JUDO");
        addUser(Role.FACILITIES, "U016", "amir", "facilities123", "Amir Hassan", "0123456716", UserStatus.ACTIVE, "");
    }

    private void addUser(Role role, String id, String username, String password, String fullName,
            String phone, UserStatus status, String extra) {
        String email = username.replace(".", "") + "@sdams.com";
        User user = UserFactory.create(role, id, username, PasswordHasher.hash(password), fullName,
                email, phone, status, extra);
        userLines.add(user.toFileLine());
    }

    // Past (completed), future, full and cancelled classes; CL008 (yesterday) still needs attendance
    private void addClasses() {
        addClass("CL001", "U004", ClassTitle.KARATE_BASICS, -14, "18:00", "19:30", Room.DOJO_1, 10, 50, ClassStatus.COMPLETED);
        addClass("CL002", "U005", ClassTitle.JUDO_THROWS, -7, "10:00", "11:30", Room.DOJO_2, 8, 60, ClassStatus.COMPLETED);
        addClass("CL003", "U006", ClassTitle.TAEKWONDO_KICKS, -3, "17:00", "18:00", Room.DOJO_3, 6, 45, ClassStatus.COMPLETED);
        addClass("CL004", "U004", ClassTitle.KARATE_KATA, 3, "18:00", "19:30", Room.DOJO_1, 10, 50, ClassStatus.OPEN);
        addClass("CL005", "U005", ClassTitle.JUDO_GROUNDWORK, 5, "10:00", "11:30", Room.DOJO_2, 2, 60, ClassStatus.FULL);
        addClass("CL006", "U004", ClassTitle.KARATE_SELF_DEFENCE, 7, "18:00", "19:00", Room.DOJO_1, 12, 40, ClassStatus.CANCELLED);
        addClass("CL007", "U006", ClassTitle.TAEKWONDO_SPARRING, 10, "17:00", "18:30", Room.DOJO_3, 8, 55, ClassStatus.OPEN);
        addClass("CL008", "U004", ClassTitle.KARATE_SPARRING, -1, "19:00", "20:00", Room.DOJO_1, 10, 50, ClassStatus.COMPLETED);
        addClass("CL009", "U005", ClassTitle.JUDO_BASICS, -40, "10:00", "11:30", Room.DOJO_2, 8, 60, ClassStatus.COMPLETED);
        addClass("CL010", "U005", ClassTitle.JUDO_THROWS, 12, "10:00", "11:30", Room.DOJO_2, 8, 60, ClassStatus.OPEN);
        addClass("CL011", "U005", ClassTitle.JUDO_RANDORI, 3, "19:00", "20:00", Room.DOJO_2, 10, 40, ClassStatus.OPEN); // overlaps CL004, to demo the booking clash
        addClass("CL012", "U006", ClassTitle.TAEKWONDO_BASICS, 0, "21:00", "22:00", Room.DOJO_3, 8, 45, ClassStatus.OPEN); // today, for the attendance dashboard
        addClass("CL013", "U015", ClassTitle.JUDO_BASICS, 6, "20:00", "21:30", Room.MAIN_HALL, 12, 55, ClassStatus.OPEN);
    }

    private void addClass(String id, String instructorId, ClassTitle title, int daysFromToday,
            String start, String end, Room room, int capacity, double fee, ClassStatus status) {
        ClassSession classSession = new ClassSession(id, instructorId, title, title.getDiscipline(),
                today.plusDays(daysFromToday), LocalTime.parse(start), LocalTime.parse(end), room,
                capacity, fee, status);
        classLines.add(classSession.toFileLine());
    }

    // Booked, cancelled, paid, refunded and unpaid bookings
    private void addBookingsAndPayments() {
        addBooking("BK001", "U008", "CL001", -20, BookingStatus.BOOKED, "PY001", 50, PaymentMethod.CARD, PaymentStatus.PAID);
        addBooking("BK002", "U009", "CL001", -19, BookingStatus.BOOKED, "PY002", 50, PaymentMethod.CASH, PaymentStatus.PAID);
        addBooking("BK003", "U010", "CL001", -18, BookingStatus.BOOKED, "PY003", 50, PaymentMethod.E_WALLET, PaymentStatus.PAID);
        addBooking("BK004", "U008", "CL002", -12, BookingStatus.BOOKED, "PY004", 60, PaymentMethod.ONLINE_BANKING, PaymentStatus.PAID);
        addBooking("BK005", "U011", "CL002", -11, BookingStatus.CANCELLED, "PY005", 60, PaymentMethod.CARD, PaymentStatus.REFUNDED);
        addBooking("BK006", "U009", "CL003", -6, BookingStatus.BOOKED, "PY006", 45, PaymentMethod.CARD, PaymentStatus.PAID);
        addBooking("BK007", "U008", "CL004", -1, BookingStatus.BOOKED, null, 0, null, null);
        addBooking("BK008", "U009", "CL005", -2, BookingStatus.BOOKED, "PY007", 60, PaymentMethod.E_WALLET, PaymentStatus.PAID);
        addBooking("BK009", "U010", "CL005", -2, BookingStatus.BOOKED, "PY008", 60, PaymentMethod.CASH, PaymentStatus.PAID);
        addBooking("BK010", "U011", "CL006", -4, BookingStatus.CANCELLED, "PY009", 40, PaymentMethod.ONLINE_BANKING, PaymentStatus.REFUNDED);
        addBooking("BK011", "U010", "CL008", -2, BookingStatus.BOOKED, "PY010", 50, PaymentMethod.CARD, PaymentStatus.PAID);
        addBooking("BK012", "U011", "CL009", -45, BookingStatus.BOOKED, "PY011", 60, PaymentMethod.CASH, PaymentStatus.PAID);
        addBooking("BK013", "U008", "CL008", -2, BookingStatus.BOOKED, null, 0, null, null);
    }

    // paymentId null means the booking isn't paid yet
    private void addBooking(String id, String studentId, String classId, int daysFromToday, BookingStatus status,
            String paymentId, double amount, PaymentMethod method, PaymentStatus paymentStatus) {
        LocalDate bookingDate = today.plusDays(daysFromToday);
        bookingLines.add(new Booking(id, studentId, classId, bookingDate, status).toFileLine());
        if (paymentId != null) {
            Payment payment = new Payment(paymentId, id, studentId, amount, method, bookingDate, paymentStatus);
            paymentLines.add(payment.toFileLine());
        }
    }

    // PRESENT, ABSENT and LATE records; ratings only for attended classes
    private void addAttendanceAndRatings() {
        addAttendance("AT001", "BK001", "CL001", "U008", AttendanceStatus.PRESENT, -14);
        addAttendance("AT002", "BK002", "CL001", "U009", AttendanceStatus.ABSENT, -14);
        addAttendance("AT003", "BK003", "CL001", "U010", AttendanceStatus.LATE, -14);
        addAttendance("AT004", "BK004", "CL002", "U008", AttendanceStatus.PRESENT, -7);
        addAttendance("AT005", "BK006", "CL003", "U009", AttendanceStatus.PRESENT, -3);
        addAttendance("AT006", "BK012", "CL009", "U011", AttendanceStatus.PRESENT, -40);

        addRating("RT001", "U008", "U004", "CL001", 5, "Clear and patient teaching.", -13);
        addRating("RT002", "U010", "U004", "CL001", 4, "Good pace, a bit crowded.", -13);
        addRating("RT003", "U008", "U005", "CL002", 4, "Learnt two new throws.", -6);
        addRating("RT004", "U011", "U005", "CL009", 3, "", -39);
    }

    private void addAttendance(String id, String bookingId, String classId, String studentId,
            AttendanceStatus status, int daysFromToday) {
        AttendanceRecord record = new AttendanceRecord(id, bookingId, classId, studentId, status,
                OFFICER_ID, today.plusDays(daysFromToday));
        attendanceLines.add(record.toFileLine());
    }

    private void addRating(String id, String studentId, String instructorId, String classId, int score,
            String comment, int daysFromToday) {
        Rating rating = new Rating(id, studentId, instructorId, classId, score, comment, today.plusDays(daysFromToday));
        ratingLines.add(rating.toFileLine());
    }

    // EQ003 and EQ005 are below their minimum stock level
    private void addEquipment() {
        addItem("EQ001", "Training mat", EquipmentCategory.MATS, 40, 20, EquipmentCondition.GOOD, -30);
        addItem("EQ002", "Heavy punching bag", EquipmentCategory.PUNCHING_BAGS, 6, 4, EquipmentCondition.GOOD, -20);
        addItem("EQ003", "Boxing gloves (pair)", EquipmentCategory.GLOVES, 8, 15, EquipmentCondition.WORN, -10);
        addItem("EQ004", "Karate gi", EquipmentCategory.UNIFORMS, 25, 10, EquipmentCondition.NEW, -5);
        addItem("EQ005", "Head guard", EquipmentCategory.PROTECTIVE_GEAR, 3, 6, EquipmentCondition.DAMAGED, -8);
        addItem("EQ006", "Focus mitts (pair)", EquipmentCategory.OTHER, 12, 5, EquipmentCondition.GOOD, -15);
    }

    private void addItem(String id, String name, EquipmentCategory category, int quantity, int minStock,
            EquipmentCondition condition, int daysFromToday) {
        Equipment item = new Equipment(id, name, category, quantity, minStock, condition, today.plusDays(daysFromToday));
        equipmentLines.add(item.toFileLine());
    }

    // Problems in every status
    private void addProblems() {
        addProblem("FP001", "U004", ProblemCategory.DAMAGED_MATS, "Torn mat in the corner.", Location.DOJO_1, -2,
                ProblemStatus.REPORTED, "", "");
        addProblem("FP002", "U005", ProblemCategory.LIGHTING, "Two ceiling lights keep flickering.", Location.DOJO_2, -6,
                ProblemStatus.IN_PROGRESS, FACILITIES_ID, "Replacement tubes ordered.");
        addProblem("FP003", "U006", ProblemCategory.AIR_CONDITIONING, "Air-conditioning is not cooling.", Location.DOJO_3, -12,
                ProblemStatus.RESOLVED, "U016", "Gas refilled and tested.");
        addProblem("FP004", "U004", ProblemCategory.PLUMBING, "Leaking tap in the changing room.", Location.CHANGING_ROOM, -1,
                ProblemStatus.REPORTED, "", "");
    }

    private void addProblem(String id, String reportedBy, ProblemCategory category, String description,
            Location location, int daysFromToday, ProblemStatus status, String assignedTo, String remarks) {
        LocalDate reportDate = today.plusDays(daysFromToday);
        FacilityProblem problem = new FacilityProblem(id, reportedBy, category, description, location,
                reportDate, status, assignedTo, remarks, reportDate);
        problemLines.add(problem.toFileLine());
    }
}
