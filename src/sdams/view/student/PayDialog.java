package sdams.view.student;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import sdams.exception.ValidationException;
import sdams.model.ClassSession;
import sdams.model.enums.PaymentMethod;
import sdams.util.Constants;
import sdams.util.MoneyUtil;
import sdams.util.Validator;
import sdams.view.common.BaseFormDialog;

/**
 * Student: see what will be paid and choose how to pay. The Payments screen then takes the payment.
 *
 * @author Player C
 */
public class PayDialog extends BaseFormDialog { // OOP: inheritance

    private final ClassSession classSession;
    private final JComboBox<PaymentMethod> methodBox = new JComboBox<>(PaymentMethod.values());

    /** Creates the form for one class. */
    public PayDialog(Component parent, ClassSession classSession) {
        super(parent, "Pay for Class");
        this.classSession = classSession;
        methodBox.setSelectedIndex(-1); // the student must choose
    }

    @Override
    protected void addFields() {
        addField(Constants.FIELD_CLASS, new JLabel(classSession.toString()));
        addField(Constants.FIELD_AMOUNT, new JLabel(MoneyUtil.formatMoney(classSession.getFee())));
        addField(Constants.FIELD_PAYMENT_METHOD, methodBox);
    }

    // OOP: overriding - this form pays instead of saving
    @Override
    protected String getSaveText() {
        return "Pay now";
    }

    @Override
    protected void onSave() throws ValidationException {
        Validator.requireSelected(Constants.FIELD_PAYMENT_METHOD, getMethod());
    }

    /** Returns the chosen payment method. */
    public PaymentMethod getMethod() {
        return (PaymentMethod) methodBox.getSelectedItem();
    }
}
