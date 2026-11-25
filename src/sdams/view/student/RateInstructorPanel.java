package sdams.view.student;

import java.util.ArrayList;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.ClassSession;
import sdams.model.Rating;
import sdams.service.AppServices;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.ErrorLabels;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Student: rate the instructor of a class they attended, once per class.
 *
 * @author Player C
 */
public class RateInstructorPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Rating ID", "Class", "Instructor", "Score", "Comment", "Date"};
    private static final int COMMENT_ROWS = 3;

    private final AppServices services;
    private final String studentId;
    private final JComboBox<ClassSession> classBox = new JComboBox<>();
    private final JTextField instructorField = new JTextField();
    private final JComboBox<Integer> scoreBox = new JComboBox<>();
    private final JTextArea commentArea = new JTextArea(COMMENT_ROWS, 0);
    private final ErrorLabels errorLabels = new ErrorLabels();

    /** Builds the rating form and the list of the student's ratings. */
    public RateInstructorPanel(AppServices services, String studentId) {
        super("Rate Instructor", "Only classes you attended can be rated, once per class.", COLUMNS, "ratings");
        this.services = services;
        this.studentId = studentId;
        addSidePanel(buildRatingForm());
    }

    private JPanel buildRatingForm() {
        for (int score = Constants.MIN_SCORE; score <= Constants.MAX_SCORE; score++) {
            scoreBox.addItem(score);
        }
        instructorField.setEditable(false); // filled in from the chosen class
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        // A box layout lets the comment box be taller than the other fields
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        addFormField(fields, Constants.FIELD_ATTENDED_CLASS, classBox);
        addFormField(fields, Constants.FIELD_INSTRUCTOR, instructorField);
        addFormField(fields, Constants.FIELD_SCORE, scoreBox);
        addFormField(fields, Constants.FIELD_COMMENT, new JScrollPane(commentArea));
        classBox.addActionListener(e -> showInstructor());
        JButton submitButton = Theme.primaryButton("Submit rating");
        submitButton.addActionListener(e -> submitRating());
        return UiHelper.formCard("Give a rating", fields, submitButton);
    }

    private void addFormField(JPanel fields, String label, JComponent field) {
        fields.add(UiHelper.fieldBlock(label, field, errorLabels.create(label)));
    }

    // OOP: overriding - also reloads the classes that can still be rated
    @Override
    public void refresh() {
        super.refresh();
        classBox.removeAllItems();
        try {
            for (ClassSession classSession : services.getRatingService().getClassesToRate(studentId)) {
                classBox.addItem(classSession);
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
        classBox.setSelectedIndex(-1);
        scoreBox.setSelectedIndex(-1);
        commentArea.setText("");
        errorLabels.clear();
    }

    private void showInstructor() {
        ClassSession classSession = (ClassSession) classBox.getSelectedItem();
        String name = "";
        try {
            if (classSession != null) {
                name = services.getUserService().getName(classSession.getInstructorId());
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
        instructorField.setText(name);
    }

    private void submitRating() {
        errorLabels.clear();
        try {
            // A new line would break the one-record-per-line file, so it becomes a space
            String comment = commentArea.getText().replace('\n', ' ');
            services.getRatingService().addRating(studentId, (ClassSession) classBox.getSelectedItem(),
                    (Integer) scoreBox.getSelectedItem(), comment);
            refresh();
            UiHelper.showInfo(this, Constants.MSG_RATED);
        } catch (ValidationException e) {
            errorLabels.show(this, e);
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<String[]> rows = new ArrayList<>();
        for (Rating rating : services.getRatingService().getByStudent(studentId)) {
            String[] row = {rating.getId(), services.getClassService().getTitle(rating.getClassId()),
                services.getUserService().getName(rating.getInstructorId()), String.valueOf(rating.getScore()),
                rating.getComment(), DateUtil.formatDate(rating.getDate())};
            if (rowContains(row, keyword)) {
                rows.add(row);
            }
        }
        return rows;
    }
}
