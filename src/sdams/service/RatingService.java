package sdams.service;

import sdams.exception.FileFormatException;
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
}
