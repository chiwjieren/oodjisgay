import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.User;
import sdams.model.UserFactory;
import sdams.model.enums.Role;
import sdams.model.enums.UserStatus;
import sdams.util.Constants;
import sdams.util.FileHandler;
import sdams.util.PasswordHasher;

/**
 * Dev tool: rewrites the data folder with fresh sample data. Not part of the app.
 * Run with reset-data.bat or reset-data.sh.
 *
 * @author Player H
 */
public class SampleDataBuilder {

    private final FileHandler fileHandler = new FileHandler();
    private final List<String> userLines = new ArrayList<>();

    /** Entry point. */
    public static void main(String[] args) throws SdamsException {
        new SampleDataBuilder().build();
        System.out.println("Sample data written to the " + Constants.DATA_FOLDER + " folder.");
    }

    private void build() throws SdamsException {
        addUsers();
        fileHandler.writeAllLines(Constants.USERS_FILE, userLines);
        // Filled in as each role is built
        List<String> empty = new ArrayList<>();
        fileHandler.writeAllLines(Constants.CLASSES_FILE, empty);
        fileHandler.writeAllLines(Constants.BOOKINGS_FILE, empty);
        fileHandler.writeAllLines(Constants.PAYMENTS_FILE, empty);
        fileHandler.writeAllLines(Constants.RATINGS_FILE, empty);
        fileHandler.writeAllLines(Constants.ATTENDANCE_FILE, empty);
        fileHandler.writeAllLines(Constants.EQUIPMENT_FILE, empty);
        fileHandler.writeAllLines(Constants.PROBLEMS_FILE, empty);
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
        addUser(Role.FACILITIES, "U013", "facilities", "facilities123", "Farid Ismail", "0123456713", UserStatus.ACTIVE, "");
        addUser(Role.ATTENDANCE, "U014", "attendance", "attendance123", "Grace Lee", "0123456714", UserStatus.ACTIVE, "");
    }

    private void addUser(Role role, String id, String username, String password, String fullName,
            String phone, UserStatus status, String extra) {
        String email = username.replace(".", "") + "@sdams.com";
        User user = UserFactory.create(role, id, username, PasswordHasher.hash(password), fullName,
                email, phone, status, extra);
        userLines.add(user.toFileLine());
    }
}
