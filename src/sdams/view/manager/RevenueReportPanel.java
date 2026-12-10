package sdams.view.manager;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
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
import sdams.view.common.CsvSaveDialog;
import sdams.view.common.SummaryCard;
import sdams.view.common.Theme;
import sdams.view.common.UiHelper;

/**
 * Manager: class registrations and revenue, monthly or yearly.
 *
 * @author Player H
 */
public class RevenueReportPanel extends BaseTablePanel { // OOP: inheritance

    private static final String[] COLUMNS = {"Period", "Class", "Registrations", "Revenue (RM)"};
    private static final String MONTHLY = "Monthly";
    private static final String YEARLY = "Yearly";
    private static final int YEAR_COLUMNS = 5;
    private static final String FILE_PREFIX = "revenue-";
    private static final String MONTH_FORMAT = "%02d";

    private final ReportService reportService;
    private final JComboBox<String> viewBox = new JComboBox<>(new String[] {MONTHLY, YEARLY});
    private final JComboBox<String> monthBox = new JComboBox<>();
    private final JTextField yearField = new JTextField(YEAR_COLUMNS);
    private final SummaryCard registrationsCard = new SummaryCard("Class registrations");
    private final SummaryCard revenueCard = new SummaryCard("Total revenue");
    // The filter last applied with Apply; the boxes above may hold changes not applied yet
    private int year;
    private boolean monthly;
    private int month; // 1 to 12
    private final List<RevenueRow> shownRows = new ArrayList<>(); // what the table shows now

    /** Builds the report. It opens on the current month. */
    public RevenueReportPanel(ReportService reportService) {
        super("Revenue Report", COLUMNS, "rows");
        this.reportService = reportService;
        for (Month month : Month.values()) {
            monthBox.addItem(month.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        viewBox.setPrototypeDisplayValue(MONTHLY + "    "); // wide enough to show the whole word
        addFilter(Constants.FIELD_VIEW, viewBox);
        addFilter(Constants.FIELD_MONTH, monthBox);
        addFilter(Constants.FIELD_YEAR, yearField);
        JButton applyButton = Theme.primaryButton(Constants.BUTTON_APPLY);
        applyButton.addActionListener(e -> applyFilter());
        addFilter(" ", applyButton); // next to the filters it applies; the empty label keeps it level
        addButton(Theme.plainButton(Constants.BUTTON_EXPORT)).addActionListener(e -> exportCsv());
        addPrintButton();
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
            monthly = MONTHLY.equals(viewBox.getSelectedItem());
            month = monthBox.getSelectedIndex() + 1; // index 0 is January
            reloadTable();
        } catch (ValidationException e) {
            UiHelper.showError(this, e.getMessage());
        }
    }

    @Override
    protected List<String[]> loadRows(String keyword) throws SdamsException {
        List<RevenueRow> report;
        if (monthly) {
            report = reportService.getRevenue(year, month);
        } else {
            report = reportService.getRevenue(year);
        }
        int registrations = 0;
        double revenue = 0;
        List<String[]> rows = new ArrayList<>();
        shownRows.clear();
        for (RevenueRow row : report) {
            if (row.getClassTitle().toLowerCase().contains(keyword)) {
                shownRows.add(row);
                rows.add(row.toReportRow()); // the table and the CSV hold the same rows
                registrations += row.getRegistrations();
                revenue += row.getRevenue();
            }
        }
        registrationsCard.setValue(String.valueOf(registrations));
        revenueCard.setValue(MoneyUtil.formatMoney(revenue));
        return rows;
    }

    // EXTRA: revenue report CSV export - reuses the attendance export, no new export code
    private void exportCsv() {
        String period = String.valueOf(year);
        if (monthly) {
            period = year + "-" + String.format(MONTH_FORMAT, month);
        }
        CsvSaveDialog.save(this, FILE_PREFIX + period, COLUMNS, shownRows);
    }

    // Clear goes back to this month
    @Override
    protected void clearFilters() {
        LocalDate today = LocalDate.now();
        viewBox.setSelectedItem(MONTHLY);
        monthBox.setSelectedIndex(today.getMonthValue() - 1);
        year = today.getYear();
        yearField.setText(String.valueOf(year));
        monthly = true;
        month = today.getMonthValue();
    }
}
