package sdams.view.common;

import java.awt.Component;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sdams.exception.ValidationException;

/**
 * The red error labels of one form, found by field name.
 *
 * @author Player H
 */
public class ErrorLabels {

    private final Map<String, JLabel> labels = new HashMap<>(); // OOP: collections

    /** Makes the error label for a field. */
    public JLabel create(String fieldName) {
        JLabel label = UiHelper.errorLabel();
        labels.put(fieldName, label);
        return label;
    }

    /** Returns a field with its label on top and its own error label underneath. */
    public JPanel fieldBlock(String fieldName, JComponent field) {
        return UiHelper.fieldBlock(fieldName, field, create(fieldName));
    }

    /** Empties every error label. */
    public void clear() {
        for (JLabel label : labels.values()) {
            UiHelper.clearErrorText(label);
        }
    }

    /** Shows the message under its field, or in a message box if the form has no such field. */
    public void show(Component parent, ValidationException e) {
        JLabel label = labels.get(e.getFieldName());
        if (label != null) {
            UiHelper.setErrorText(label, e.getMessage());
        } else {
            UiHelper.showError(parent, e.getMessage());
        }
    }
}
