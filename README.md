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
- **Students:** add, edit, search and delete students, with their belt level.
- **Payment Records:** view and search every payment, filtered by date range and status.
- Deleting an account makes it inactive instead of removing it, so its history stays.
  A deleted student's upcoming bookings are cancelled and refunded.
- Dashboard: active staff, active students, payments this month.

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
- **Payments:** pay for a booked class (cash, card, online banking or e-wallet) after a
  confirmation, and see their payment history.
- **Rate Instructor:** rate the instructor (1 to 5 with a comment) of a class they attended.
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
- One payment per booking. Cancelling a paid booking refunds it.
- An instructor can change or delete a facility problem only while it is still Reported.
- Dates are `dd/MM/yyyy`, times are 24-hour `HH:mm`, money is shown in RM.
