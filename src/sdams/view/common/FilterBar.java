package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import sdams.exception.ValidationException;
import sdams.util.Constants;

/**
 * The search box, filters and Clear button above a table. It tells its screen when to reload.
 *
 * @author Player H
 */
public class FilterBar extends JPanel { // OOP: inheritance

    private final BaseTablePanel screen; // OOP: association - the screen this bar filters
    private final JTextField searchField = new JTextField(Theme.SEARCH_COLUMNS);
    private final List<JComboBox<String>> comboFilters = new ArrayList<>();
    private final List<DateField> dateFilters = new ArrayList<>();

    /** Builds the search box and the Clear button. */
    public FilterBar(BaseTablePanel screen) {
        super(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        this.screen = screen;
        UiHelper.alignLeft(this);
        setOpaque(false);
        add(labelled(Constants.LABEL_SEARCH, searchField));
        JButton clearButton = Theme.plainButton(Constants.BUTTON_CLEAR);
        clearButton.addActionListener(e -> clearAll());
        add(labelled(" ", clearButton)); // an empty label keeps the button level with the fields
        // Search while typing
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                screen.reloadTable();
            }
        });
    }

    /** Returns the search text in lower case. */
    public String getKeyword() {
        return searchField.getText().trim().toLowerCase();
    }

    /** Adds a labelled filter before the Clear button, which is always last. */
    public void addFilter(String label, JComponent component) {
        add(labelled(label, component), getComponentCount() - 1);
    }

    /** Adds a combo filter with "All" plus one choice per value. */
    public JComboBox<String> addComboFilter(String label, Object[] values) {
        JComboBox<String> box = new JComboBox<>();
        box.addItem(Constants.FILTER_ALL);
        for (Object value : values) {
            box.addItem(value.toString());
        }
        addFilter(label, box);
        comboFilters.add(box);
        box.addActionListener(e -> screen.reloadTable());
        return box;
    }

    /** Adds a date filter that is applied when Enter is pressed. */
    public DateField addDateFilter(String label) {
        DateField field = new DateField(label);
        addFilter(label, field);
        dateFilters.add(field);
        field.addActionListener(e -> applyDate(field));
        return field;
    }

    // Checks the date once, on Enter, then reloads
    private void applyDate(DateField field) {
        try {
            field.readDate();
            screen.checkFilters();
            screen.reloadTable();
        } catch (ValidationException e) {
            UiHelper.showError(screen, e.getMessage());
        }
    }

    private JPanel labelled(String label, JComponent component) {
        JPanel block = new JPanel(new BorderLayout(0, Theme.SMALL_GAP));
        block.setOpaque(false);
        block.add(Box.createVerticalStrut(Theme.FIELD_HEIGHT), BorderLayout.WEST); // same height for every field
        block.add(UiHelper.fieldLabel(label), BorderLayout.NORTH);
        block.add(component, BorderLayout.CENTER);
        return block;
    }

    private void clearAll() {
        searchField.setText("");
        for (JComboBox<String> box : comboFilters) {
            box.setSelectedIndex(0);
        }
        for (DateField field : dateFilters) {
            field.clear();
        }
        screen.clearFilters();
        screen.reloadTable();
    }
}
