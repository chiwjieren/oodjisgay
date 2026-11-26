package sdams.view.instructor;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.FacilityProblem;
import sdams.model.enums.MenuItem;
import sdams.service.AppServices;
import sdams.service.RatingService;
import sdams.util.DateUtil;
import sdams.view.common.DashboardPanel;
import sdams.view.common.StarRating;
import sdams.view.common.SummaryCard;

/**
 * Instructor home screen: upcoming classes, open problems they reported, and their average rating.
 *
 * @author Player J
 */
public class InstructorDashboard extends DashboardPanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Class", "Date", "Time", "Booked", "Status"};

    private final AppServices services;
    private final String instructorId;
    private final SummaryCard upcomingCard = addCard("Upcoming classes");
    private final SummaryCard problemsCard = addCard("Open facility problems");
    private final SummaryCard ratingCard = addCard("Average rating");

    /** Builds the dashboard for one instructor. */
    public InstructorDashboard(AppServices services, String instructorId) {
        super("Upcoming classes", COLUMNS);
        this.services = services;
        this.instructorId = instructorId;
        addQuickAction(MenuItem.MY_CLASSES);
        addQuickAction(MenuItem.REPORT_PROBLEMS);
        addQuickAction(MenuItem.MY_RATINGS);
    }

    @Override
    protected List<String[]> loadSummary() throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (ClassSession classSession : services.getClassService().getByInstructor(instructorId)) {
            if (classSession.isOpenOrFull()) {
                int booked = services.getBookingService().countActiveBookings(classSession.getId());
                rows.add(new String[] {classSession.getTitle(), DateUtil.formatDate(classSession.getDate()),
                    classSession.getTimeText(), classSession.getSeatsText(booked), classSession.getStatus().name()});
            }
        }
        int openProblems = 0;
        for (FacilityProblem problem : services.getFacilityProblemService().getByReporter(instructorId)) {
            if (problem.isOpen()) {
                openProblems++;
            }
        }
        RatingService ratingService = services.getRatingService();
        double average = ratingService.getAverageScore(ratingService.getByInstructor(instructorId));
        upcomingCard.setValue(String.valueOf(rows.size()));
        problemsCard.setValue(String.valueOf(openProblems));
        ratingCard.setValue(StarRating.format(average, ratingCard.getValueFont())); // EXTRA: stars
        return rows;
    }
}
