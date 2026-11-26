package sdams.view.instructor;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.SdamsException;
import sdams.model.Rating;
import sdams.service.AppServices;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.StarRating;
import sdams.view.common.SummaryCard;

/**
 * Instructor: view and search the ratings students gave them.
 *
 * @author Player J
 */
public class MyRatingsPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Rating ID", "Class", "Student", "Score", "Comment", "Date"};

    private final AppServices services;
    private final String instructorId;
    private final SummaryCard averageCard = new SummaryCard("Average score");
    private final SummaryCard totalCard = new SummaryCard("Total ratings");

    /** Builds the screen for one instructor. Read-only, so it has no buttons. */
    public MyRatingsPanel(AppServices services, String instructorId) {
        super("My Ratings", "Scores and comments given by students.", COLUMNS, "ratings");
        this.services = services;
        this.instructorId = instructorId;
        addSummaryCard(averageCard);
        addSummaryCard(totalCard);
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<Rating> ratings = services.getRatingService().getByInstructor(instructorId);
        // The cards always show every rating; the search only filters the table
        double average = services.getRatingService().getAverageScore(ratings);
        averageCard.setValue(StarRating.format(average, averageCard.getValueFont())); // EXTRA: stars
        totalCard.setValue(String.valueOf(ratings.size()));
        List<String[]> rows = new ArrayList<>();
        for (Rating rating : ratings) {
            String[] row = {rating.getId(), services.getClassService().getTitle(rating.getClassId()),
                services.getUserService().getName(rating.getStudentId()), String.valueOf(rating.getScore()),
                rating.getComment(), DateUtil.formatDate(rating.getDate())};
            if (rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }
}
