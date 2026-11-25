package sdams.view.manager;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.RevenueRow;
import sdams.service.ReportService;
import sdams.util.Constants;
import sdams.util.MoneyUtil;
import sdams.util.Validator;
import sdams.view.common.BaseTablePanel;
import sdams.view.common.SummaryCard;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Manager: class registrations and revenue, monthly or yearly.
 *
 * @author Player H
 */
public class RevenueReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Period", "Class", "Registrations", "Revenue"};
    private static final String MONTHLY = "Monthly";
    private static final String YEARLY = "Yearly";
    private static final int YEAR_COLUMNS = 5;

    private final ReportService reportService;
    private final JComboBox<String> viewBox = new JComboBox<>(new String[] {MONTHLY, YEARLY});
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final JTextField yearField = new JTextField(YEAR_COLUMNS);
    private final SummaryCard registrationsCard = new SummaryCard("Class registrations");
    private final SummaryCard revenueCard = new SummaryCard("Total revenue");
    private int year; // the last valid year, read when Apply is pressed

    /** Builds the report. It opens on the current month. */
    public RevenueReportPanel(ReportService reportService) {
        super("Revenue Report", "Paid class registrations and total revenue. Refunds are not counted.",
                COLUMNS, "rows");
        this.reportService = reportService;
        for (Month month : Month.values()) {
            monthBox.addItem(month.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        viewBox.setPrototypeDisplayValue(MONTHLY + "    "); // wide enough to show the whole word
        addFilter(Constants.FIELD_VIEW, viewBox);
        addFilter(Constants.FIELD_MONTH, monthBox);
        addFilter(Constants.FIELD_YEAR, yearField);
        addButton(Theme.primaryButton("Apply filter")).addActionListener(e -> applyFilter());
        viewBox.addActionListener(e -> monthBox.setEnabled(MONTHLY.equals(viewBox.getSelectedItem())));
        addSummaryCard(registrationsCard);
        addSummaryCard(revenueCard);
        clearFilters();
    }

    // The year is checked once here, not on every search keystroke
    private void applyFilter() {
        try {
            year = Validator.requireWholeNumber(Constants.FIELD_YEAR, yearField.getText(),
                    Constants.MIN_YEAR, Constants.MAX_YEAR);
            reloadTable();
        } catch (ValidationException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<RevenueRow> report;
        if (MONTHLY.equals(viewBox.getSelectedItem())) {
            report = reportService.getRevenue(year, monthBox.getSelectedIndex() + 1); // index 0 is January
        } else {
            report = reportService.getRevenue(year);
        }
        int registrations = 0;
        double revenue = 0;
        List<String[]> rows = new ArrayList<>();
        for (RevenueRow row : report) {
            if (row.getClassTitle().toLowerCase().contains(keyword)) {
                rows.add(new String[] {row.getPeriod(), row.getClassTitle(), String.valueOf(row.getRegistrations()),
                    MoneyUtil.formatMoney(row.getRevenue())});
                registrations += row.getRegistrations();
                revenue += row.getRevenue();
            }
        }
        registrationsCard.setValue(String.valueOf(registrations));
        revenueCard.setValue(MoneyUtil.formatMoney(revenue));
        return rows;
    }

    // Clear goes back to this month
    @Override
    protected void clearFilters() {
        LocalDate today = LocalDate.now();
        viewBox.setSelectedItem(MONTHLY);
        monthBox.setSelectedIndex(today.getMonthValue() - 1);
        year = today.getYear();
        yearField.setText(String.valueOf(year));
    }
}
