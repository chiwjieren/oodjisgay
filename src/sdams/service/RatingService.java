package sdams.service;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.Rating;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;
import sdams.util.Validator;

/**
 * Stores students' ratings of instructors in ratings.txt.
 *
 * @author Player C
 */
public class RatingService extends BaseService<Rating> { // OOP: inheritance

    private static final int FIELD_COUNT = 7;

    // OOP: association - a rating needs the class and the attendance record
    private final ClassService classService;
    private final AttendanceService attendanceService;

    /** Uses ratings.txt and the RT prefix. */
    public RatingService(FileHandler fileHandler, ClassService classService, AttendanceService attendanceService) {
        super(fileHandler, Constants.RATINGS_FILE, Constants.RATING_PREFIX);
        this.classService = classService;
        this.attendanceService = attendanceService;
    }

    @Override
    protected Rating parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        int score = Integer.parseInt(parts[4]);
        if (score < Constants.MIN_SCORE || score > Constants.MAX_SCORE) {
            throw new FileFormatException(Constants.MSG_SCORE);
        }
        return new Rating(parts[0], parts[1], parts[2], parts[3], score, parts[5], DateUtil.parseDate(parts[6]));
    }

    /** Saves a rating for a class the student attended. score is null if none was chosen. */
    public Rating addRating(String studentId, ClassSession classSession, Integer score, String comment)
            throws SdamsException {
        Validator.requireSelected(Constants.FIELD_ATTENDED_CLASS, classSession);
        Validator.requireSelected(Constants.FIELD_SCORE, score);
        String cleanComment = Validator.optionalText(Constants.FIELD_COMMENT, comment);
        checkAttended(studentId, classSession.getId());
        checkNotRatedBefore(studentId, classSession.getId());
        Rating rating = new Rating(nextId(), studentId, classSession.getInstructorId(), classSession.getId(),
                score, cleanComment);
        add(rating);
        return rating;
    }

    /** Returns the classes the student attended and hasn't rated yet. */
    public List<ClassSession> getClassesToRate(String studentId) throws SdamsException {
        List<ClassSession> results = new ArrayList<>();
        for (ClassSession classSession : classService.getAll()) {
            if (attendanceService.hasAttended(studentId, classSession.getId())
                    && !hasRated(studentId, classSession.getId())) {
                results.add(classSession);
            }
        }
        return results;
    }

    /** Returns every rating a student gave. */
    public List<Rating> getByStudent(String studentId) throws SdamsException {
        List<Rating> results = new ArrayList<>();
        for (Rating rating : getAll()) {
            if (rating.getStudentId().equals(studentId)) {
                results.add(rating);
            }
        }
        return results;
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

    // Pack §7: only PRESENT or LATE students can rate
    private void checkAttended(String studentId, String classId) throws SdamsException {
        if (!attendanceService.hasAttended(studentId, classId)) {
            throw new BusinessRuleException(Constants.MSG_RATE_ATTENDED);
        }
    }

    private void checkNotRatedBefore(String studentId, String classId) throws SdamsException {
        if (hasRated(studentId, classId)) {
            throw new BusinessRuleException(Constants.MSG_ALREADY_RATED);
        }
    }

    private boolean hasRated(String studentId, String classId) throws SdamsException {
        for (Rating rating : getByStudent(studentId)) {
            if (rating.getClassId().equals(classId)) {
                return true;
            }
        }
        return false;
    }
}
