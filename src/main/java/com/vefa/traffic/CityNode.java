package com.vefa.traffic;

/**
 * Represents a city in the traffic graph. Each city contains a list of
 * outgoing roads stored in a fixed-size array (as required in the
 * Data Structures course context).
 *
 * Roads are directed references to neighboring cities with distances/weights.
 */
public class CityNode {

    /** Name of the city. */
    private final String name;

    /** Fixed-size array of outgoing roads (max 10 connections for course limits). */
    private final Road[] roads;

    /** Number of currently added roads. */
    private int roadCount;

    /**
     * Creates a city node with a name.
     *
     * @param name name of the city
     */
    public CityNode(String name) {
        this.name = name;
        this.roads = new Road[10];   // fixed-size adjacency list
        this.roadCount = 0;
    }

    /** @return the name of the city */
    public String getName() {
        return name;
    }

    /**
     * Adds a road from this city to the destination.
     * NOTE: This graph structure is intentionally lightweight and
     * uses a fixed-size array for demonstration purposes.
     *
     * @param destination City being connected
     * @param distance    distance/weight of the road
     */
    public void addRoad(CityNode destination, int distance) {
        if (roadCount < roads.length) {
            roads[roadCount++] = new Road(destination, distance);
        } else {
            // Not resizing on purpose (DS course constraint)
            System.err.println("Warning: Maximum number of roads reached for city " + name);
        }
    }

    /**
     * @return raw road array. Only the first {@code getRoadCount()} items are valid.
     */
    public Road[] getRoads() {
        return roads;
    }

    /**
     * @return number of valid outgoing roads
     */
    public int getRoadCount() {
        return roadCount;
    }
}
