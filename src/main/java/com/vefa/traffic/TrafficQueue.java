package com.vefa.traffic;

import java.time.LocalDate;

/**
 * A fixed-size circular FIFO queue used for storing historical traffic values.
 *
 * <p>This queue keeps the last {@code capacity} entries (date + value) and
 * automatically overwrites the oldest entry when full. It is used by
 * {@link RoadHistoryManager} to compute historical averages for traffic
 * prediction.</p>
 */
public class TrafficQueue {

    /** Dates associated with each traffic value (kept for completeness). */
    private final LocalDate[] dates;

    /** Stored traffic values. */
    private final double[] values;

    /** Maximum number of stored entries. */
    private final int capacity;

    /** Current number of items in the queue. */
    private int size;

    /** Index of the oldest entry. */
    private int start;

    /** Index where the next entry will be written. */
    private int end;

    /**
     * Creates a new circular queue with the given capacity.
     *
     * @param capacity maximum number of items to store
     */
    public TrafficQueue(int capacity) {
        this.capacity = capacity;
        this.dates = new LocalDate[capacity];
        this.values = new double[capacity];
        this.size = 0;
        this.start = 0;
        this.end = 0;
    }

    /**
     * Adds a new traffic record to the queue. Overwrites the oldest
     * entry if the queue is full.
     *
     * @param date  date of the observation
     * @param value traffic value
     */
    public void enqueue(LocalDate date, double value) {
        dates[end] = date;
        values[end] = value;

        // advance end pointer
        end = (end + 1) % capacity;

        if (size < capacity) {
            size++;
        } else {
            // queue is full → drop the oldest element
            start = (start + 1) % capacity;
        }
    }

    /**
     * Computes the average of all stored traffic values.
     *
     * @return average traffic value or 0 if queue is empty
     */
    public double getAverage() {
        if (size == 0) {
            return 0.0;
        }

        double total = 0.0;
        for (int i = 0; i < size; i++) {
            int idx = (start + i) % capacity;
            total += values[idx];
        }
        return total / size;
    }
}
