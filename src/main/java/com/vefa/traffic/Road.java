package com.vefa.traffic;

/**
 * Represents a directed edge in the traffic graph.
 * A Road stores a reference to the destination city and
 * the distance/weight between two cities.
 *
 * In this project, the Graph is undirected, so each road
 * is added twice (A→B and B→A).
 */
public class Road {

    /** Destination city for this road. */
    private final CityNode destination;

    /** Distance or weight of the edge. */
    private final int distance;

    /**
     * Constructs a road connecting this city to a destination.
     *
     * @param destination the target city node
     * @param distance    the distance or weight of the road
     */
    public Road(CityNode destination, int distance) {
        this.destination = destination;
        this.distance = distance;
    }

    /** @return the destination city */
    public CityNode getDestination() {
        return destination;
    }

    /** @return the distance/weight of this road */
    public int getDistance() {
        return distance;
    }
}
