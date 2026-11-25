package sdams.service;

import java.util.List;
import sdams.exception.FileFormatException;
import sdams.exception.SdamsException;
import sdams.model.ClassSession;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.Discipline;
import sdams.util.Constants;
import sdams.util.DateUtil;
import sdams.util.FileHandler;

/**
 * Creates, updates and finds class sessions in classes.txt.
 *
 * @author Player J
 */
public class ClassService extends BaseService<ClassSession> { // OOP: inheritance

    private static final int FIELD_COUNT = 11;

    /** Uses classes.txt and the CL prefix. */
    public ClassService(FileHandler fileHandler) {
        super(fileHandler, Constants.CLASSES_FILE, Constants.CLASS_PREFIX);
    }

    // OOP: polymorphism (overriding) - each service reads its own line format
    @Override
    protected ClassSession parseLine(String[] parts) throws FileFormatException {
        checkFieldCount(parts, FIELD_COUNT);
        return new ClassSession(parts[0], parts[1], parts[2], Discipline.valueOf(parts[3]),
                DateUtil.parseDate(parts[4]), DateUtil.parseTime(parts[5]), DateUtil.parseTime(parts[6]),
                parts[7], Integer.parseInt(parts[8]), Double.parseDouble(parts[9]),
                ClassStatus.valueOf(parts[10]));
    }

    // A class that has started and isn't cancelled is shown as COMPLETED
    @Override
    protected void afterLoad(List<ClassSession> classes) throws SdamsException {
        boolean changed = false;
        for (ClassSession classSession : classes) {
            boolean stillRunning = classSession.getStatus() == ClassStatus.OPEN
                    || classSession.getStatus() == ClassStatus.FULL;
            if (stillRunning && classSession.isPast()) {
                classSession.setStatus(ClassStatus.COMPLETED);
                changed = true;
            }
        }
        if (changed) {
            saveAll(classes);
        }
    }

    /** Returns the class title, or the ID if the class no longer exists. */
    public String getTitle(String classId) throws SdamsException {
        ClassSession classSession = findOrNull(classId);
        if (classSession == null) {
            return classId;
        }
        return classSession.getTitle();
    }
}
