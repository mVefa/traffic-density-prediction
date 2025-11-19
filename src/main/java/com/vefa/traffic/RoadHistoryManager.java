package com.vefa.traffic;

import java.time.LocalDate;

/**
 * Manages historical traffic data for each road.
 * <p>
 * For every unique road name, a {@link TrafficQueue} is stored inside
 * a {@link RoadHistoryEntry}. The manager provides:
 * <ul>
 *   <li>FIFO-based update for road traffic values</li>
 *   <li>A simple prediction method that combines the historical average
 *       with the current model value</li>
 * </ul>
 *
 * This implementation uses a fixed-size array for entries, which is
 * sufficient for the scale of this course project.
 */
public class RoadHistoryManager {

    /** Fixed-size array of road history entries. */
    private final RoadHistoryEntry[] entries;

    /** Number of valid entries stored in the array. */
    private int size;

    /**
     * Creates a manager with a given maximum number of roads.
     *
     * @param capacity maximum number of distinct roads to track
     */
    public RoadHistoryManager(int capacity) {
        this.entries = new RoadHistoryEntry[capacity];
        this.size = 0;
    }

    /**
     * Returns the {@link TrafficQueue} associated with the given road.
     * If the road has not been seen before, a new entry is created.
     *
     * @param roadName name of the road (e.g. "İstanbul-Ankara")
     * @return a non-null {@link TrafficQueue} for that road
     */
    public TrafficQueue getQueueForRoad(String roadName) {
        // Search for existing entry
        for (int i = 0; i < size; i++) {
            if (entries[i].roadName.equals(roadName)) {
                return entries[i].queue;
            }
        }

        // Create a new entry if not found
        if (size >= entries.length) {
            // For this project we just log a warning; in a real system
            // we might resize the array or use a dynamic collection.
            throw new IllegalStateException("Maximum number of road history entries reached.");
        }

        RoadHistoryEntry entry = new RoadHistoryEntry(roadName);
        entries[size++] = entry;
        return entry.queue;
    }

    /**
     * Updates the historical traffic data for a road by enqueuing a new value.
     *
     * @param roadName   name of the road
     * @param date       date of the observation
     * @param modelValue model-based traffic value for that date
     */
    public void updateRoad(String roadName, LocalDate date, double modelValue) {
        getQueueForRoad(roadName).enqueue(date, modelValue);
    }

    /**
     * Predicts the current traffic for a road by combining:
     * <ul>
     *   <li>the historical average from its {@link TrafficQueue}</li>
     *   <li>the current model-based value</li>
     * </ul>
     * using a weighted average: 0.6 * avg + 0.4 * modelValue.
     *
     * @param roadName   name of the road
     * @param modelValue current model-based value
     * @return predicted traffic value
     */
    public double getPrediction(String roadName, double modelValue) {
        TrafficQueue queue = getQueueForRoad(roadName);
        double avg = queue.getAverage();
        return 0.6 * avg + 0.4 * modelValue;
    }
}
