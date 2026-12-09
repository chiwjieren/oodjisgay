package sdams.view.student;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import sdams.exception.SdamsException;
import sdams.model.Rating;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.service.AppServices;
import sdams.view.common.AcademyTable;
import sdams.view.common.ReadOnlyTableModel;
import sdams.view.common.Refreshable;
import sdams.view.common.StarRating;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Student: each instructor's overall score from all students and classes.
 * Other students' names and comments are not shown.
 *
 * @author Player C
 */
public class InstructorScoresPanel extends JPanel implements Refreshable { // OOP: inheritance + interface

    private static final String[] COLUMNS = {"Instructor", "Overall score", "Ratings"};
    private static final int VISIBLE_ROWS = 4; // header included; more rows scroll

    private final AppServices services;
    private final ReadOnlyTableModel tableModel = new ReadOnlyTableModel(COLUMNS);
    private final AcademyTable table = new AcademyTable(tableModel); // OOP: composition

    /** Builds the small table. refresh() fills it. */
    public InstructorScoresPanel(AppServices services) {
        super(new BorderLayout(0, Theme.GAP));
        this.services = services;
        setOpaque(false);
        table.setRowSorter(tableModel.createSorter());
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, VISIBLE_ROWS * Theme.TABLE_ROW_HEIGHT)); // full width anyway
        add(UiHelper.fieldLabel("Instructor overall scores"), BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            tableModel.setRowCount(0);
            for (User instructor : services.getUserService().getActiveByRole(Role.INSTRUCTOR)) {
                List<Rating> ratings = services.getRatingService().getByInstructor(instructor.getId());
                double average = services.getRatingService().getAverageScore(ratings);
                tableModel.addRow(new String[] {instructor.getFullName(),
                    StarRating.format(average, table.getFont()), String.valueOf(ratings.size())});
            }
        } catch (SdamsException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }
}
