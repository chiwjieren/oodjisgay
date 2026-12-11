package sdams.view.common;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;

/**
 * Standard Add/Edit dialog: fields in two columns, red errors, Cancel and Save.
 * A subclass adds its fields and writes onSave().
 *
 * @author Player H
 */
public abstract class BaseFormDialog { // OOP: abstract class

    private final Component parent;
    private final String title;
    private static final int FIELDS_PER_ROW = 2;

    private final JPanel formPanel = new JPanel();
    private JPanel currentRow; // the row the next field goes into
    private final ErrorLabels errorLabels = new ErrorLabels();
    private JDialog dialog; // OOP: composition - this form has a JDialog window
    private boolean saved = false;

    /** Remembers the parent screen and the title. */
    protected BaseFormDialog(Component parent, String title) {
        this.parent = parent;
        this.title = title;
        formPanel.setOpaque(false);
        // Rows stack top to bottom; each row is only as tall as its own fields
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    }

    /** Adds the form's fields with addField(). Called once, when the dialog opens. */
    protected abstract void addFields();

    /** Validates and saves through a service. Throw ValidationException for a bad field. */
    protected abstract void onSave() throws SdamsException;

    /** Returns the text of the main button. Override it when "Save" doesn't fit. */
    protected String getSaveText() {
        return "Save";
    }

    /** Adds a labelled field with its own error label. */
    protected void addField(String label, JComponent field) {
        if (currentRow == null || currentRow.getComponentCount() == FIELDS_PER_ROW) {
            currentRow = new JPanel(new GridLayout(1, FIELDS_PER_ROW, Theme.PADDING, 0));
            currentRow.setOpaque(false);
            formPanel.add(currentRow);
        }
        currentRow.add(errorLabels.fieldBlock(label, field));
    }

    /** Shows the dialog and waits until it closes. Returns true if the user saved. */
    public boolean open() {
        addFields(); // OOP: template method - each dialog adds its own fields
        dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title,
                Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = new JPanel(new BorderLayout(0, Theme.GAP));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));
        content.add(UiHelper.title(title), BorderLayout.NORTH);
        content.add(formPanel, BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.SOUTH);
        dialog.add(content);
        dialog.pack();
        // Forms with only short fields would pack too narrow to read
        if (dialog.getWidth() < Theme.DIALOG_MIN_WIDTH) {
            dialog.setSize(Theme.DIALOG_MIN_WIDTH, dialog.getHeight());
        }
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true); // blocks until the dialog closes
        return saved;
    }

    private JPanel buildButtons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        buttons.setOpaque(false);
        // Cancels the last gap, so Save lines up with the fields
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, -Theme.GAP));
        JButton cancelButton = Theme.plainButton("Cancel");
        JButton saveButton = Theme.primaryButton(getSaveText());
        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.getRootPane().setDefaultButton(saveButton); // Enter saves
        UiHelper.closeOnEscape(dialog);
        saveButton.addActionListener(e -> save());
        buttons.add(cancelButton);
        buttons.add(saveButton);
        return buttons;
    }

    private void save() {
        errorLabels.clear();
        try {
            onSave(); // OOP: polymorphism - each dialog saves its own record
            saved = true;
            dialog.dispose();
        } catch (ValidationException e) { // OOP: custom exceptions - the field name says where to show it
            errorLabels.show(dialog, e);
        } catch (SdamsException e) {
            UiHelper.showError(dialog, e.getMessage());
        }
    }
}
