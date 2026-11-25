package sdams.model;

/**
 * One line of the revenue report: a class's paid registrations and revenue in a period.
 *
 * @author Player H
 */
public class RevenueRow {

    private final String period;
    private final String classTitle;
    private int registrations;
    private double revenue;

    /** Starts with no registrations. period is e.g. 11/2026 or 2026. */
    public RevenueRow(String period, String classTitle) {
        this.period = period;
        this.classTitle = classTitle;
    }

    /** Counts one more paid registration. */
    public void addPayment(double amount) {
        registrations++;
        revenue += amount;
    }

    /** Returns the period, e.g. 11/2026 or 2026. */
    public String getPeriod() {
        return period;
    }

    /** Returns the class title. */
    public String getClassTitle() {
        return classTitle;
    }

    /** Returns how many paid registrations the class had. */
    public int getRegistrations() {
        return registrations;
    }

    /** Returns the total paid for the class. */
    public double getRevenue() {
        return revenue;
    }
}
