package com.vefa.traffic;

/**
 * Simple undirected graph implementation for the traffic network.
 * Each city is represented by a {@link CityNode} and roads are stored
 * inside each city as adjacency information.
 *
 * This implementation is intentionally lightweight and array–based
 * because it was designed for a Data Structures course project.
 */
public class Graph {

    /** Fixed-size array of cities (up to 20). */
    private final CityNode[] cities;

    /** Number of cities currently stored in the array. */
    private int cityCount;

    public Graph() {
        this.cities = new CityNode[20];
        this.cityCount = 0;
    }

    /**
     * Adds a new city to the graph.
     *
     * @param name name of the city to add
     */
    public void addCity(String name) {
        if (cityCount >= cities.length) {
            // In a real-world project we would resize the array or use a List,
            // but for this course project a fixed limit is enough.
            throw new IllegalStateException("Maximum number of cities reached.");
        }
        cities[cityCount++] = new CityNode(name);
    }

    /**
     * Adds an undirected road between two cities.
     *
     * @param city1    name of the first city
     * @param city2    name of the second city
     * @param distance distance or weight of the road
     */
    public void addRoad(String city1, String city2, int distance) {
        CityNode c1 = getCity(city1);
        CityNode c2 = getCity(city2);

        if (c1 != null && c2 != null) {
            c1.addRoad(c2, distance);
            c2.addRoad(c1, distance);
        }
    }

    /**
     * Returns the city at the given index, or {@code null} if out of range.
     */
    public CityNode getCity(int index) {
        if (index >= 0 && index < cityCount) {
            return cities[index];
        }
        return null;
    }

    /**
     * Finds a city by its name.
     *
     * @param name city name
     * @return matching {@link CityNode} or {@code null} if not found
     */
    public CityNode getCity(String name) {
        for (int i = 0; i < cityCount; i++) {
            if (cities[i].getName().equals(name)) {
                return cities[i];
            }
        }
        return null;
    }

    /**
     * @return number of cities currently in the graph
     */
    public int getCityCount() {
        return cityCount;
    }

    /**
     * Returns the index of the city with the given name, or -1 if not found.
     */
    public int getIndex(String name) {
        for (int i = 0; i < cityCount; i++) {
            if (cities[i].getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the internal array of cities.
     * <p>
     * Note: only the first {@link #getCityCount()} elements are valid;
     * the remaining slots may be {@code null}.
     */
    public CityNode[] getCities() {
        return cities;
    }
}
