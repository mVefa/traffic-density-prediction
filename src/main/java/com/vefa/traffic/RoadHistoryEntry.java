package com.vefa.traffic;

/**
 * Stores historical traffic data for a specific road.
 *
 * <p>Each road has:
 * <ul>
 *     <li>a unique road name (e.g. "Istanbul-Ankara")</li>
 *     <li>a {@link TrafficQueue} holding the last N traffic values</li>
 * </ul>
 *
 * The queue size is fixed to 7 entries (one week of data), which is
 * sufficient for this course project.
 */
public class RoadHistoryEntry {

    /** Name of the road represented by this entry. */
    public final String roadName;

    /** FIFO queue storing the last traffic values for this road. */
    public final TrafficQueue queue;

    /**
     * Creates a road history entry with a fixed queue capacity.
     *
     * @param roadName name of the road
     */
    public RoadHistoryEntry(String roadName) {
        this.roadName = roadName;

        // Keep last 7 entries → representing last 7 days (a week's history).
        this.queue = new TrafficQueue(7);
    }
}
