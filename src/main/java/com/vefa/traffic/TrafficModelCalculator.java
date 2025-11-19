package com.vefa.traffic;

/**
 * Simple traffic model that generates a synthetic traffic density value
 * based on:
 * <ul>
 *     <li>a base density value,</li>
 *     <li>day-of-week coefficient,</li>
 *     <li>time-range coefficient,</li>
 *     <li>and a small random noise.</li>
 * </ul>
 *
 * The output is not meant to reflect real-world data, but to provide
 * realistic-looking variation for the course project.
 */
public class TrafficModelCalculator {

    /** Amplitude of random noise added to the model (±NOISE_RANGE/2). */
    private static final double NOISE_RANGE = 60.0;

    /**
     * Computes a model-based traffic value.
     *
     * @param baseDensity base traffic level (e.g. 100)
     * @param day         day-of-week wrapper providing a coefficient
     * @param time        time range (morning/afternoon/evening/night)
     * @return synthetic traffic density value
     */
    public double calculateModelValue(int baseDensity, DayOfWeekWrapper day, TimeRange time) {
        double dayCoeff = day.getCoefficient();
        double timeCoeff = time.getCoefficient();

        // Random noise in range [-NOISE_RANGE/2, +NOISE_RANGE/2]
        double randomNoise = (Math.random() * NOISE_RANGE) - (NOISE_RANGE / 2.0);

        return baseDensity * dayCoeff * timeCoeff + randomNoise;
    }
}
