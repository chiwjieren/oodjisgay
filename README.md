# SDAMS - Self Defence Academy Management System

SDAMS is a Java Swing desktop app for running a self defence academy that teaches
Karate, Judo, Taekwondo and MMA. It handles staff and student accounts, class
scheduling, bookings and payments, attendance, instructor ratings, equipment and
facility problems, and reports for the manager.

All data is kept in plain text files in the `data/` folder (one record per line,
fields separated by `|`). There is no database and no third-party library: just the JDK.

Group assignment for CT038-3-2-OODJ (Object Oriented Development with Java).

## How to run

Needs JDK 17 or newer.

| Task | Windows | macOS / Linux / Git Bash |
|---|---|---|
| Build | `build.bat` | `./build.sh` |
| Run | `run.bat` | `./run.sh` |
| Run the rule checks | `test.bat` | `./test.sh` |
| Reset the sample data | `reset-data.bat` | `./reset-data.sh` |

The project also opens in Eclipse (import as an existing project) and VS Code
(with the Java extension pack). The main class is `sdams.Main`.

## Sample logins

| Role | Username | Password |
|---|---|---|
| Manager | `manager` | `manager123` |
| Administrator | `admin` | `admin123` |
| Instructor (Karate) | `kenji` | `instructor123` |
| Instructor (Judo) | `maria` | `instructor123` |
| Instructor (Taekwondo) | `minho` | `instructor123` |
| Instructor (Judo) | `kelwintan` | `instructor67` |
| Student | `alif`, `meiling`, `ravi`, `sarah` | `student123` |
| Facilities Officer | `facilities`, `amir` | `facilities123` |
| Attendance Officer | `attendance` | `attendance123` |

`admin.siti`, `ryan` and `jason` are inactive accounts, so they can't log in.
If `users.txt` is ever empty, the app creates the account `manager` / `manager123`.

## Roles and features

Everyone logs in on the same screen and only sees the menu for their own role.
Every role has a **Dashboard** with a few summary numbers and a **My Profile** page
to update their name, email and phone and change their password.

### Manager
Runs the academy and looks after the administrators.
- **Administrators:** add, edit, search and delete administrator accounts.
- **Staff Report:** list every staff member, filtered by role, with totals per role.
- **Revenue Report:** money received per class for a chosen month or year, with export to Excel (CSV).
- Dashboard: revenue and registrations this month, active administrators and staff.

### Administrator
Manages the people who use the system.
- **Staff:** add, edit, search and delete instructors, facilities officers and attendance officers.
  An instructor is given one discipline.
- **Students:** add, edit, search and delete students.
- **Payment Records:** see who has paid, the payment method, and which bookings are unpaid or
  failed. Filter by date range and status.
- Deleting an account makes it inactive instead of removing it, so its history stays.
  A deleted student's upcoming bookings are cancelled and refunded.
- Dashboard: active staff, active students, payments this month, unpaid bookings.

### Instructor
Teaches classes in their own discipline.
- **My Classes:** add, edit and cancel their classes (title, date, time, room, capacity, fee).
  Cancelling a class cancels its bookings and refunds paid ones.
- **Facility Problems:** report a problem (category, location, description), and edit or
  delete it while it hasn't been picked up yet.
- **My Ratings:** see the ratings students gave them, with the average score in stars.
- Dashboard: upcoming classes, open facility problems, average rating.

### Student
Books and pays for classes.
- **Book Classes:** browse upcoming classes, filtered by discipline and date, and book one.
- **My Bookings:** see their bookings, reschedule one to another class of the same
  discipline, or cancel it (a paid booking is refunded).
- **Payments:** see every booking with its payment status. Double-click one to
  pay by cash, card, online banking or e-wallet. A failed payment can be tried again, and a
  paid one shows when and how it was paid. Online payment uses a QR code (see "Online payment").
- **My Attendance:** see their own attendance for each class (present, absent or late) with
  totals and an attendance percentage.
- **Rate Instructor:** rate the instructor (1 to 5 with a comment) of a class they attended, and
  see every instructor's overall score from all students.
- Dashboard: upcoming classes, unpaid bookings, classes attended.

### Facilities Officer
Looks after the equipment and the building.
- **Equipment Inventory:** add, edit, search and delete equipment (category, quantity,
  minimum stock level, condition).
- **Facility Problems:** take on problems reported by instructors: set the status
  (Reported, In Progress, Resolved), assign a facilities officer and add remarks.
- **Stock Report:** every item's stock level, with items below their minimum shown in red.
- Dashboard: equipment items, low-stock items, open problems.

### Attendance Officer
Records who came to each class.
- **Take Attendance:** pick a date, then one of that day's classes, and mark each booked
  student Present, Absent or Late.
- **Attendance Records:** search and filter saved records and correct a status.
- **Attendance Report:** totals by student or by class, with students under 80% attendance
  highlighted, and export to Excel (CSV).
- Dashboard: today's classes, classes still to mark, records taken, late count.

## Extra features

Beyond the features the assignment asks for:

- Role dashboards with summary cards
- My Profile and change password
- Passwords stored as SHA-256 hashes, never as plain text
- Login lockout after 3 wrong passwords in a row (until the app restarts)
- Click a column header to sort any table
- A student can't book two classes at the same time
- An instructor can't teach two classes at once, and a room can't hold two classes at once
- Attendance report and revenue report export to CSV (opens in Excel)
- Send a low-attendance warning email from the attendance report: it opens your email app with
  the letter written and addressed to the student
- Tables shade the row under the mouse and say when they are empty; Enter saves a form and
  Escape closes it
- Print button on every report and record list, using Java's own printing (Microsoft Print to PDF
  also saves a PDF)
- Low-stock items highlighted in red
- Low-attendance warning (under 80%) in the attendance report
- Average instructor rating with stars, e.g. `4.5 ★★★★☆`
- Date and time pickers, and drop-down lists for class titles, rooms, locations and officers
- Confirmation before a payment is saved
- Clear error messages under each field

## Main rules

- A class can't be booked once it is full, cancelled or has started. A class becomes Full
  when its last seat is taken and Open again when a seat frees up.
- A booking can be rescheduled or cancelled only before its class starts.
- Once students have booked a class, its date, time and discipline can't change.
- Completed and cancelled classes can't be edited.
- Attendance can be taken only once a class has started.
- A student can rate a class only if they were marked Present or Late, and only once.
- One paid payment per booking. An online payment that is not completed is saved as FAILED and can
  be tried again. Cancelling a paid booking marks it REFUNDED in SDAMS only, not in Stripe.
- An instructor can change or delete a facility problem only while it is still Reported.
- Dates are `dd/MM/yyyy`, times are 24-hour `HH:mm`, money is shown in RM.

## Online payment (Stripe test mode)

Optional. No real money is used. It uses Java's built-in `HttpClient`, no libraries.

1. Create a free Stripe account and copy the **test** secret key (it starts with `sk_test_`).
2. Put the key on the first line of `stripe-key.txt` in the project folder. Git ignores this file.
3. Log in as a student, open Payments, double-click a booking. Choose Card,
   Online banking or E-wallet, and click Pay now.
4. Scan the QR code, or click Open in browser. For a card, use Stripe's test card
   `4242 4242 4242 4242` with any future date and any CVC.

SDAMS asks Stripe every 3 seconds. Paid is saved as PAID; cancelled is saved as FAILED.
Without a key, or with Cash, the payment is saved directly after the confirmation.
The QR picture comes from api.qrserver.com, which receives only the payment link.

## Workflows

The activity diagrams for these are in `docs/diagrams/` (`login-workflow.png`,
`class-workflow.png`, `facility-workflow.png`).

**Login** (`LoginFrame.login` → `AuthService.login`)
1. Empty username or password: "Enter your username and password."
2. Username already locked after 3 failures: "Account locked after 3 failed attempts."
3. Wrong username or password: the failure is counted. The 3rd one locks the username,
   otherwise "Invalid username or password."
4. Inactive account: "This account is inactive. Contact an administrator."
5. Otherwise `Session.start(user)` runs, `MainFrame` opens, and the sidebar is built from
   `user.getMenuItems()`, so each role sees only its own menu and dashboard.

**Class** (Instructor → Student → Attendance Officer)
1. The instructor adds a class. It is checked for bad fields and instructor or room
   clashes, then saved as OPEN.
2. A student books it. The booking is refused if the class is full, cancelled, started,
   already booked by them, or clashes with another of their classes. The last seat makes the class FULL.
3. The student pays for the booking and the payment is saved as PAID.
4. If the instructor cancels the class, its bookings are cancelled and the payments refunded.
5. Otherwise, once the class time passes it is marked COMPLETED, the attendance officer
   marks each student Present, Absent or Late, and a Present or Late student can rate the
   instructor once.

**Facility problem** (Instructor → Facilities Officer)
1. The instructor reports a problem (category, location, description). It is saved as REPORTED.
2. While it is REPORTED the instructor can still edit or delete it.
3. A facilities officer assigns an officer, adds remarks and sets it IN_PROGRESS
   (from then on the instructor can't change it), then RESOLVED. The status only moves forward.

## OOP concepts

Every use below is tagged in the code with a `// OOP:` comment.

| # | Concept | Where in the code | Why it fits |
|---|---|---|---|
| 1 | Classes and objects | Every class in `model/`; `Main` creates `FileHandler` and the services (`AppServices`) | Each real thing (student, class, booking) is an object |
| 2 | Encapsulation | Private fields with validating setters, e.g. `Rating.setScore(int)` rejects anything outside 1-5 | Bad data can't get into an object |
| 3 | Constructors, overloading, `this(...)` | Each entity has a "new record" constructor that calls the "loaded from file" one with `this(...)`, e.g. `ClassSession` (new classes start OPEN). `FileHandler()` and `FileHandler(String dataFolder)` | New and loaded records need different inputs |
| 4 | Inheritance and `super` | `User` → `Manager`, `Administrator`, `Instructor`, `Student`, `FacilitiesOfficer`, `AttendanceOfficer`; `BaseEntity` → every entity; `BaseService` → every service; `BaseTablePanel` / `BaseFormDialog` → screens; `SdamsException` → 4 exceptions. `User`'s constructor calls `super(id)` | Shared code is written once |
| 5 | Polymorphism (overriding) | `getRole()`, `getMenuItems()`, `getExtra()` in each role; `toFileLine()`, `matches()`; `parseLine()` in each service; `onSave()` in each dialog | One call, different behaviour per subclass. `MainFrame` builds any role's menu with `user.getMenuItems()` |
| 6 | Polymorphism (overloading) | `ReportService.getRevenue(int year)` / `getRevenue(int year, int month)`; `Validator.requireWholeNumber(field, value)` / `(field, value, min, max)`; `ClassService.getClassesForAttendance()` / `(LocalDate date)` | The same idea with different inputs |
| 7 | Abstract classes | `BaseEntity`, `User` (abstract `getRole()`, `getMenuItems()`), `BaseService<T>` (abstract `parseLine()`), `BaseTablePanel`, `BaseFormDialog`, `UserTablePanel`, `UserFormDialog`, `SdamsException` | They can't exist alone and force subclasses to fill the gaps |
| 8 | Interfaces | `FileRecord.toFileLine()`, `Searchable.matches()`, `Reportable.toReportRow()`, `Refreshable.refresh()`. `CsvExporter.export` takes any `Reportable` (`AttendanceSummary`, `RevenueRow`) | A contract shared by unrelated classes |
| 9 | `static` | `Validator`, `IdGenerator.nextId`, `Session.getCurrentUser`, `DateUtil`, `PasswordHasher.hash`, `UserFactory.fromFileLine`, `Constants` | Belongs to the class, not to an object |
| 10 | `final` | `Constants` fields, `BaseEntity.id`, `final class Validator`, `BaseService.getAll()` (the template method can't be overridden) | Can't be changed or overridden by mistake |
| 11 | Access modifiers | `private` fields everywhere; `protected` constructors and helpers in `BaseService` (`add`, `update`, `delete`, `saveAll`); `public` methods for the screens | Only expose what others need |
| 12 | Composition, aggregation, association | `MainFrame` has a `HeaderBar`, `Sidebar` and content area; every service has a `FileHandler`; `BookingService` uses `ClassService` and `PaymentService`; `Booking` holds `studentId` and `classId` (association by ID) | Objects are built from parts, not only by inheritance |
| 13 | Exceptions and custom exceptions | `SdamsException` → `ValidationException`, `RecordNotFoundException`, `FileFormatException`, `BusinessRuleException`. `BaseFormDialog` catches `ValidationException` to show the message under the field; `BaseService.getAll()` skips a bad line with a `FileFormatException` warning | Clear messages instead of crashes |
| 14 | Collections and generics | `ArrayList<T>`, `BaseService<T extends BaseEntity>`, `HashMap<String, Integer>` (login failures in `AuthService`), `EnumMap<Role, Integer>` (staff totals in `ReportService`), `LinkedHashMap` (attendance totals) | Store and group records |
| 15 | Enums with fields and methods | `Role(displayName)` with `getDisplayName()`, `ClassTitle`, `MenuItem`, every status, `Discipline` | Fixed allowed values, no typo strings |
| 16 | `toString`, `equals`, `hashCode` | `BaseEntity` compares by ID; `ClassSession.toString()` shows the title, date and time in combo boxes | Objects compare and display correctly |
| 17 | Factory method | `UserFactory.create(Role, ...)` and `UserFactory.fromFileLine(...)` return the right subclass as a `User` | Login code doesn't care which role it gets |
| 18 | Upcasting, downcasting, `instanceof` | `UserFactory` returns a `Student` as a `User` (upcast); `MainFrame` uses `screen instanceof Refreshable refreshable`; `StaffFormDialog` downcasts to `Instructor` to read the discipline | Shows the difference, used safely |
| 19 | Template method | `BaseService.getAll()` calls each subclass's `parseLine()`; `BaseFormDialog` calls `addFields()` and `onSave()`; `BaseTablePanel` fills its table from the subclass | The steps are fixed once; subclasses fill in the details |
