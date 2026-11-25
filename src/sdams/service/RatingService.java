package sdams.service;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.Rating;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

/**
 * Stores students' ratings of instructors in ratings.txt.
 *
 * @author Player C
 */
public class RatingService extends BaseService<Rating> { // OOP: inheritance

    private static final int FIELD_COUNT = 7;

    /** Uses ratings.txt and the RT prefix. */
    public RatingService(FileHandler fileHandler) {
        super(fileHandler, Constants.RATINGS_FILE, Constants.RATING_PREFIX);
    }

    @Override
    protected Rating parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new Rating(parts[0], parts[1], parts[2], parts[3], Integer.parseInt(parts[4]),
                parts[5], DateUtil.parseDate(parts[6]));
    }

    /** Returns every rating an instructor received. */
    public List<Rating> getByInstructor(String instructorId) throws SdamsException {
        List<Rating> results = new ArrayList<>();
        for (Rating rating : getAll()) {
            if (rating.getInstructorId().equals(instructorId)) {
                results.add(rating);
            }
        }
        return results;
    }

    /** Returns the average score of a list of ratings, or 0 if the list is empty. */
    public double getAverageScore(List<Rating> ratings) {
        if (ratings.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (Rating rating : ratings) {
            total += rating.getScore();
        }
        return (double) total / ratings.size();
    }
}
