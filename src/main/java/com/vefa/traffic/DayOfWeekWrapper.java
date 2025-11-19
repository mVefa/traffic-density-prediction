package com.vefa.traffic;

import java.time.LocalDate;

/**
 * Represents a simplified day-of-week model used to assign
 * traffic coefficients for the synthetic traffic generator.
 *
 * <p>This is intentionally implemented as a class with static
 * instances instead of a Java enum due to the educational
 * structure of the project.</p>
 */
public class DayOfWeekWrapper {

    /** Name of the day (e.g., "MONDAY"). */
    private final String name;

    /** Traffic coefficient for this day. */
    private final double coefficient;

    public DayOfWeekWrapper(String name, double coefficient) {
        this.name = name;
        this.coefficient = coefficient;
    }

    /** @return the day name */
    public String getName() {
        return name;
    }

    /** @return traffic coefficient for the day */
    public double getCoefficient() {
        return coefficient;
    }

    // --- Static predefined days ---
    public static final DayOfWeekWrapper MONDAY    = new DayOfWeekWrapper("MONDAY",    1.0);
    public static final DayOfWeekWrapper TUESDAY   = new DayOfWeekWrapper("TUESDAY",   0.9);
    public static final DayOfWeekWrapper WEDNESDAY = new DayOfWeekWrapper("WEDNESDAY", 1.1);
    public static final DayOfWeekWrapper THURSDAY  = new DayOfWeekWrapper("THURSDAY",  1.0);
    public static final DayOfWeekWrapper FRIDAY    = new DayOfWeekWrapper("FRIDAY",    1.3);
    public static final DayOfWeekWrapper SATURDAY  = new DayOfWeekWrapper("SATURDAY",  1.5);
    public static final DayOfWeekWrapper SUNDAY    = new DayOfWeekWrapper("SUNDAY",    1.4);

    /**
     * Returns all predefined day wrappers.
     */
    public static DayOfWeekWrapper[] values() {
        return new DayOfWeekWrapper[]{
                MONDAY, TUESDAY, WEDNESDAY,
                THURSDAY, FRIDAY, SATURDAY, SUNDAY
        };
    }

    /**
     * Maps a LocalDate to the corresponding DayOfWeekWrapper.
     *
     * @param date the input date
     * @return matching day wrapper (defaults to Monday if not found)
     */
    public static DayOfWeekWrapper fromDate(LocalDate date) {
        String dayName = date.getDayOfWeek().toString();

        for (DayOfWeekWrapper d : values()) {
            if (d.getName().equals(dayName)) {
                return d;
            }
        }

        // Fallback – never really triggered, but prevents null return.
        return MONDAY;
    }
}
