package sdams.view.student;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.URI;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import sdams.exception.SdamsException;
import sdams.model.OnlinePayment;
import sdams.service.OnlinePaymentService;
import sdams.service.QrCodeService;
import sdams.util.Constants;
import sdams.util.MoneyUtil;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Shows the QR code of a payment page and waits until the student has paid or cancels.
 *
 * @author Player C
 */
public class QrPaymentDialog { // EXTRA: online payment with QR code

    private static final int QR_SIZE = 360;
    private static final int CHECK_EVERY_MS = 3000;

    private final OnlinePaymentService paymentService;
    private final OnlinePayment online;
    private final JDialog dialog; // OOP: composition
    private final JLabel qrLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel statusLabel = UiHelper.subtitle(Constants.MSG_WAITING_PAYMENT);
    private final Timer timer = new Timer(CHECK_EVERY_MS, e -> checkPayment());
    private boolean paid = false;

    /** Builds the window for one payment. */
    public QrPaymentDialog(Component parent, OnlinePaymentService paymentService, OnlinePayment online) {
        this.paymentService = paymentService;
        this.online = online;
        dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Scan to pay",
                Dialog.ModalityType.APPLICATION_MODAL);
        // Closing with X is the same as Cancel, so the payment page never stays open by mistake
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancelPayment();
            }
        });

        JPanel content = new JPanel(new BorderLayout(0, Theme.GAP));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));
        content.add(buildTop(), BorderLayout.NORTH);
        qrLabel.setPreferredSize(new Dimension(QR_SIZE, QR_SIZE));
        content.add(qrLabel, BorderLayout.CENTER);
        content.add(buildBottom(), BorderLayout.SOUTH);
        dialog.add(content);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
    }

    /** Shows the window until the payment ends. Returns true if it was paid. */
    public boolean open() {
        showQrCode();
        timer.start();
        dialog.setVisible(true); // blocks until the window closes
        return paid;
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(new GridLayout(0, 1));
        top.setOpaque(false);
        top.add(UiHelper.title("Scan to pay " + MoneyUtil.formatMoney(online.getAmount())));
        top.add(UiHelper.subtitle(Constants.MSG_TEST_MODE));
        return top;
    }

    private JPanel buildBottom() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, Theme.GAP, 0));
        buttons.setOpaque(false);
        JButton cancelButton = Theme.dangerButton("Cancel payment");
        JButton browserButton = Theme.plainButton("Open in browser");
        JButton checkButton = Theme.primaryButton("Check payment");
        cancelButton.addActionListener(e -> cancelPayment());
        browserButton.addActionListener(e -> openBrowser());
        checkButton.addActionListener(e -> checkPayment());
        buttons.add(cancelButton);
        buttons.add(browserButton);
        buttons.add(checkButton);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, Theme.GAP));
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        return bottom;
    }

    // Without the picture the student can still use Open in browser
    private void showQrCode() {
        try {
            qrLabel.setIcon(new ImageIcon(new QrCodeService().createQrCode(online.getUrl(), QR_SIZE)));
        } catch (SdamsException e) {
            qrLabel.setText(Constants.MSG_NO_QR);
        }
    }

    // Runs every 3 seconds and when Check payment is clicked
    private void checkPayment() {
        try {
            if (paymentService.checkPaid(online)) {
                close(true);
                return;
            }
            statusLabel.setText(Constants.MSG_WAITING_PAYMENT);
            timer.start(); // starts again if an error had stopped it
        } catch (SdamsException e) {
            timer.stop(); // don't repeat the same error; Check payment tries again
            statusLabel.setText(e.getMessage());
        }
    }

    private void cancelPayment() {
        timer.stop();
        try {
            close(paymentService.cancel(online));
        } catch (SdamsException e) {
            // The page may still be open, so let the student choose
            if (UiHelper.confirm(dialog, e.getMessage() + "\n" + Constants.MSG_CONFIRM_CLOSE_ANYWAY)) {
                close(false);
            } else {
                timer.start();
            }
        }
    }

    private void openBrowser() {
        try {
            Desktop.getDesktop().browse(URI.create(online.getUrl()));
        } catch (IOException | UnsupportedOperationException e) {
            UiHelper.showError(dialog, Constants.MSG_NO_BROWSER);
        }
    }

    private void close(boolean wasPaid) {
        paid = wasPaid;
        timer.stop();
        dialog.dispose();
    }
}
