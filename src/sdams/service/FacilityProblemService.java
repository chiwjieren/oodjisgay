package sdams.service;

import sdams.exception.FileFormatException;
import sdams.model.FacilityProblem;
import sdams.model.enums.ProblemCategory;
import sdams.model.enums.ProblemStatus;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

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
                parts[4], DateUtil.parseDate(parts[5]), ProblemStatus.valueOf(parts[6]), parts[7],
                parts[8], DateUtil.parseDate(parts[9]));
    }
}
