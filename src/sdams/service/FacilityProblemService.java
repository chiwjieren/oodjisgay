package sdams.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import sdams.exception.BusinessRuleException;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.FacilityProblem;
import sdams.model.enums.Location;
import sdams.model.enums.ProblemCategory;
import sdams.model.enums.ProblemStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;
import sdams.util.Validator;

/**
 * Stores facility problems in facility_problems.txt.
 *
 * @author Player J
 */
public class FacilityProblemService extends BaseService<FacilityProblem> { // OOP: inheritance

    private static final int FIELD_COUNT = 10;

    /** Uses facility_problems.txt and the FP prefix. */
    public FacilityProblemService(FileHandler fileHandler) {
        super(fileHandler, Constants.PROBLEMS_FILE, Constants.PROBLEM_PREFIX);
    }

    @Override
    protected FacilityProblem parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new FacilityProblem(parts[0], parts[1], ProblemCategory.valueOf(parts[2]), parts[3],
                Location.valueOf(parts[4]), DateUtil.parseDate(parts[5]), ProblemStatus.valueOf(parts[6]),
                parts[7], parts[8], DateUtil.parseDate(parts[9]));
    }

    /** Instructor: validates and saves a new REPORTED problem. */
    public FacilityProblem reportProblem(String instructorId, ProblemCategory category, String description,
            Location location) throws SdamsException {
        Validator.requireSelected(Constants.FIELD_CATEGORY, category);
        Validator.requireSelected(Constants.FIELD_LOCATION, location);
        String cleanDescription = Validator.requireText(Constants.FIELD_DESCRIPTION, description);
        FacilityProblem problem = new FacilityProblem(nextId(), instructorId, category, cleanDescription,
                location);
        add(problem);
        return problem;
    }

    /** Instructor: changes their own problem while it is still REPORTED. */
    public void updateByInstructor(String problemId, String instructorId, ProblemCategory category,
            String description, Location location) throws SdamsException {
        FacilityProblem problem = findEditableProblem(problemId, instructorId);
        Validator.requireSelected(Constants.FIELD_CATEGORY, category);
        Validator.requireSelected(Constants.FIELD_LOCATION, location);
        problem.setLocation(location);
        problem.setDescription(Validator.requireText(Constants.FIELD_DESCRIPTION, description));
        problem.setCategory(category);
        problem.setLastUpdated(LocalDate.now());
        update(problem);
    }

    /** Instructor: deletes their own problem while it is still REPORTED. */
    public void deleteByInstructor(String problemId, String instructorId) throws SdamsException {
        findEditableProblem(problemId, instructorId);
        delete(problemId);
    }

    /** Facilities Officer: updates the status, the officer it is assigned to (user ID) and the remarks. */
    public void updateByOfficer(String problemId, ProblemStatus status, String assignedOfficerId, String remarks)
            throws SdamsException {
        FacilityProblem problem = findById(problemId);
        Validator.requireSelected(Constants.FIELD_STATUS, status);
        Validator.requireSelected(Constants.FIELD_ASSIGNED_TO, assignedOfficerId);
        // REPORTED -> IN_PROGRESS -> RESOLVED; going back would let the instructor edit it again
        if (status.ordinal() < problem.getStatus().ordinal()) {
            throw new ValidationException(Constants.FIELD_STATUS, Constants.MSG_PROBLEM_STATUS_BACK);
        }
        problem.setAssignedTo(assignedOfficerId); // OOP: association by ID - links to a Facilities Officer
        problem.setRemarks(Validator.optionalText(Constants.FIELD_REMARKS, remarks));
        problem.setStatus(status);
        problem.setLastUpdated(LocalDate.now());
        update(problem);
    }

    /** Returns the problems one instructor reported. */
    public List<FacilityProblem> getByReporter(String instructorId) throws SdamsException {
        List<FacilityProblem> results = new ArrayList<>();
        for (FacilityProblem problem : getAll()) {
            if (problem.getReportedBy().equals(instructorId)) {
                results.add(problem);
            }
        }
        return results;
    }

    /** Returns the problem if this instructor reported it and it is still REPORTED. */
    public FacilityProblem findEditableProblem(String problemId, String instructorId) throws SdamsException {
        FacilityProblem problem = findById(problemId);
        if (!problem.getReportedBy().equals(instructorId)) {
            throw new BusinessRuleException(Constants.MSG_NOT_YOUR_RECORD);
        }
        if (!problem.isEditableByInstructor()) {
            throw new BusinessRuleException(Constants.MSG_PROBLEM_LOCKED);
        }
        return problem;
    }
}
