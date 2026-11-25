package sdams.model;

import java.time.LocalDate;
import sdams.exception.ValidationException;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * A student's score (1 to 5) and comment for an instructor, for one class.
 *
 * @author Player C
 */
public class Rating extends BaseEntity { // OOP: inheritance

    private final String studentId; // OOP: association by ID
    private final String instructorId;
    private final String classId;
    private int score;
    private String comment;
    private final LocalDate date;

    // OOP: constructor overloading + this(...) - a new rating is dated today
    /** Creates a new rating. The score is checked by its setter. */
    public Rating(String id, String studentId, String instructorId, String classId, int score,
            String comment) throws ValidationException {
        this(id, studentId, instructorId, classId, score, comment, LocalDate.now());
        setScore(score); // OOP: encapsulation - a score outside 1 to 5 can't get in
    }

    /** Creates a rating loaded from the file. */
    public Rating(String id, String studentId, String instructorId, String classId, int score,
            String comment, LocalDate date) {
        super(id);
        this.studentId = studentId;
        this.instructorId = instructorId;
        this.classId = classId;
        this.score = score;
        this.comment = comment;
        this.date = date;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), studentId, instructorId, classId,
                String.valueOf(score), comment, DateUtil.formatDate(date));
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || classId.toLowerCase().contains(keyword)
                || comment.toLowerCase().contains(keyword);
    }

    /** Returns the student's user ID. */
    public String getStudentId() {
        return studentId;
    }

    /** Returns the instructor's user ID. */
    public String getInstructorId() {
        return instructorId;
    }

    /** Returns the class ID. */
    public String getClassId() {
        return classId;
    }

    /** Returns the score. */
    public int getScore() {
        return score;
    }

    /** Sets the score. It must be from 1 to 5. */
    public void setScore(int score) throws ValidationException {
        if (score < Constants.MIN_SCORE || score > Constants.MAX_SCORE) {
            throw new ValidationException(Constants.FIELD_SCORE, Constants.MSG_SCORE);
        }
        this.score = score;
    }

    /** Returns the comment. */
    public String getComment() {
        return comment;
    }

    /** Sets the comment. */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /** Returns the date. */
    public LocalDate getDate() {
        return date;
    }
}
