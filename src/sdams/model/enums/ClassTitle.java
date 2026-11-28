package sdams.model.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * The classes the academy offers. Each title belongs to one discipline.
 *
 * @author Player J
 */
public enum ClassTitle { // OOP: enum with fields - each title knows its discipline
    KARATE_BASICS(Discipline.KARATE, "Karate Basics"),
    KARATE_KATA(Discipline.KARATE, "Karate Kata"),
    KARATE_SELF_DEFENCE(Discipline.KARATE, "Karate Self Defence"),
    KARATE_SPARRING(Discipline.KARATE, "Karate Sparring"),
    JUDO_BASICS(Discipline.JUDO, "Judo Basics"),
    JUDO_THROWS(Discipline.JUDO, "Judo Throws"),
    JUDO_GROUNDWORK(Discipline.JUDO, "Judo Groundwork"),
    JUDO_RANDORI(Discipline.JUDO, "Judo Randori"),
    TAEKWONDO_BASICS(Discipline.TAEKWONDO, "Taekwondo Basics"),
    TAEKWONDO_KICKS(Discipline.TAEKWONDO, "Taekwondo Kicks"),
    TAEKWONDO_POOMSAE(Discipline.TAEKWONDO, "Taekwondo Poomsae"),
    TAEKWONDO_SPARRING(Discipline.TAEKWONDO, "Taekwondo Sparring"),
    MMA_BASICS(Discipline.MMA, "MMA Basics"),
    MMA_STRIKING(Discipline.MMA, "MMA Striking"),
    MMA_GRAPPLING(Discipline.MMA, "MMA Grappling"),
    MMA_SPARRING(Discipline.MMA, "MMA Sparring"),
    SELF_DEFENCE_BASICS(Discipline.OTHER, "Self Defence Basics"),
    FITNESS_CONDITIONING(Discipline.OTHER, "Fitness and Conditioning"),
    WEAPONS_DEFENCE(Discipline.OTHER, "Weapons Defence");

    private final Discipline discipline;
    private final String displayName;

    ClassTitle(Discipline discipline, String displayName) {
        this.discipline = discipline;
        this.displayName = displayName;
    }

    /** Returns the titles of one discipline, for the title drop-down. */
    public static List<ClassTitle> forDiscipline(Discipline discipline) {
        List<ClassTitle> titles = new ArrayList<>();
        for (ClassTitle title : values()) {
            if (title.discipline == discipline) {
                titles.add(title);
            }
        }
        return titles;
    }

    /** Returns the discipline this class belongs to. */
    public Discipline getDiscipline() {
        return discipline;
    }

    /** Returns the text shown to the user. */
    public String getDisplayName() {
        return displayName;
    }

    /** Combo boxes show the display name. */
    @Override
    public String toString() {
        return displayName;
    }
}
