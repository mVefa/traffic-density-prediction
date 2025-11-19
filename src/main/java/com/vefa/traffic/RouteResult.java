package com.vefa.traffic;

/**
 * Represents the result of a route computation.
 * <p>
 * The class stores the final ordered list of {@link CityNode} instances forming the optimal path.
 * If the path is empty, it means that no route could be found between the selected cities.
 */
public class RouteResult {

    /** Ordered list of cities forming the route. */
    private final CityNode[] path;

    /**
     * Creates a new RouteResult.
     *
     * @param path an array of CityNode objects representing the route in order.
     */
    public RouteResult(CityNode[] path) {
        this.path = path;
    }

    /**
     * Returns the route as an ordered list of cities.
     *
     * @return an array of CityNode objects.
     */
    public CityNode[] getPath() {
        return path;
    }

    /**
     * Checks if the resulting path is empty, meaning no route was found.
     *
     * @return true if no route exists, false otherwise.
     */
    public boolean isEmpty() {
        return path == null || path.length == 0;
    }
}
