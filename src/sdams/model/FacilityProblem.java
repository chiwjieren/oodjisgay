package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.Location;
import sdams.model.enums.ProblemCategory;
import sdams.model.enums.ProblemStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * A problem reported by an instructor and handled by the facilities officer.
 *
 * @author Player J
 */
public class FacilityProblem extends BaseEntity { // OOP: inheritance

    private final String reportedBy; // OOP: association by ID - the instructor
    private ProblemCategory category;
    private String description;
    private Location location;
    private final LocalDate reportDate;
    private ProblemStatus status;
    private String assignedTo;
    private String remarks;
    private LocalDate lastUpdated;

    // OOP: constructor overloading + this(...) - a new problem starts REPORTED, dated today
    /** Creates a new problem. */
    public FacilityProblem(String id, String reportedBy, ProblemCategory category,
            String description, Location location) {
        this(id, reportedBy, category, description, location, LocalDate.now(),
                ProblemStatus.REPORTED, "", "", LocalDate.now());
    }

    /** Creates a problem loaded from the file. */
    public FacilityProblem(String id, String reportedBy, ProblemCategory category,
            String description, Location location, LocalDate reportDate, ProblemStatus status,
            String assignedTo, String remarks, LocalDate lastUpdated) {
        super(id);
        this.reportedBy = reportedBy;
        this.category = category;
        this.description = description;
        this.location = location;
        this.reportDate = reportDate;
        this.status = status;
        this.assignedTo = assignedTo;
        this.remarks = remarks;
        this.lastUpdated = lastUpdated;
    }

    /** Returns true until the problem is RESOLVED. */
    public boolean isOpen() {
        return status != ProblemStatus.RESOLVED;
    }

    /** The instructor may change or delete it only before work starts. */
    public boolean isEditableByInstructor() {
        return status == ProblemStatus.REPORTED;
    }

    @Override
    public String toFileLine() {
        return String.join(Constants.DELIMITER, getId(), reportedBy, category.name(), description,
                location.name(), DateUtil.formatDate(reportDate), status.name(), assignedTo, remarks,
                DateUtil.formatDate(lastUpdated));
    }

    @Override
    public boolean matches(String keyword) {
        return getId().toLowerCase().contains(keyword)
                || category.getDisplayName().toLowerCase().contains(keyword)
                || description.toLowerCase().contains(keyword)
                || location.getDisplayName().toLowerCase().contains(keyword);
    }

    /** Returns the instructor's user ID. */
    public String getReportedBy() {
        return reportedBy;
    }

    /** Returns the category. */
    public ProblemCategory getCategory() {
        return category;
    }

    /** Sets the category. */
    public void setCategory(ProblemCategory category) {
        this.category = category;
    }

    /** Returns the description. */
    public String getDescription() {
        return description;
    }

    /** Sets the description. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Returns the location. */
    public Location getLocation() {
        return location;
    }

    /** Sets the location. */
    public void setLocation(Location location) {
        this.location = location;
    }

    /** Returns the report date. */
    public LocalDate getReportDate() {
        return reportDate;
    }

    /** Returns the status. */
    public ProblemStatus getStatus() {
        return status;
    }

    /** Sets the status. */
    public void setStatus(ProblemStatus status) {
        this.status = status;
    }

    /** Returns who is fixing it. */
    public String getAssignedTo() {
        return assignedTo;
    }

    /** Sets who is fixing it. */
    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    /** Returns the officer's remarks. */
    public String getRemarks() {
        return remarks;
    }

    /** Sets the officer's remarks. */
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    /** Returns the date of the last change. */
    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    /** Sets the date of the last change. */
    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
