package com.vefa.traffic;

/**
 * Represents different time-of-day ranges used for the synthetic
 * traffic model. Each range has a coefficient indicating how much
 * it affects the traffic density calculation.
 *
 * <p>This class behaves similarly to an enum but is implemented as
 * a regular class with static instances to match the educational
 * structure of the project.</p>
 */
public class TimeRange {

    /** Human-readable name of the time range (e.g., "MORNING"). */
    private final String name;

    /** Traffic coefficient for this time of day. */
    private final double coefficient;

    /**
     * Creates a new time range descriptor.
     *
     * @param name        display name of the time range
     * @param coefficient multiplier for traffic density
     */
    public TimeRange(String name, double coefficient) {
        this.name = name;
        this.coefficient = coefficient;
    }

    /** @return the name of the time range */
    public String getName() {
        return name;
    }

    /** @return the coefficient for the time range */
    public double getCoefficient() {
        return coefficient;
    }

    @Override
    public String toString() {
        return name;
    }

    // --- Predefined time ranges ---
    public static final TimeRange NIGHT      = new TimeRange("NIGHT",      0.5);
    public static final TimeRange MORNING    = new TimeRange("MORNING",    1.2);
    public static final TimeRange MIDDAY     = new TimeRange("MIDDAY",     1.0);
    public static final TimeRange AFTERNOON  = new TimeRange("AFTERNOON",  1.3);
    public static final TimeRange EVENING    = new TimeRange("EVENING",    1.1);

    /**
     * @return all predefined time ranges
     */
    public static TimeRange[] values() {
        return new TimeRange[]{NIGHT, MORNING, MIDDAY, AFTERNOON, EVENING};
    }
}
