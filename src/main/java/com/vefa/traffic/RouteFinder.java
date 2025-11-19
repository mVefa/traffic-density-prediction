package com.vefa.traffic;

import java.time.LocalDate;

/**
 * Finds an optimal route between two cities on the graph using a
 * Dijkstra-like algorithm where the edge cost is affected by both
 * the road distance and the predicted traffic density.
 *
 * <p>The total cost of a road is computed as:
 * <pre>
 *   cost = distance * (1 + prediction / 100)
 * </pre>
 * where {@code prediction} is obtained from {@link RoadHistoryManager}
 * and {@link TrafficModelCalculator}.</p>
 */
public class RouteFinder {

    private static final int BASE_TRAFFIC_VALUE = 100;

    /**
     * Computes the optimal route between two cities for a given date and time range.
     *
     * @param graph           the road network
     * @param start           name of the starting city
     * @param end             name of the destination city
     * @param date            date used for day-of-week mapping
     * @param timeRange       time-of-day range
     * @param historyManager  manager providing historical traffic data
     * @param modelCalculator traffic model calculator
     * @return a {@link RouteResult} containing the path (may be empty if no route is found)
     */
    public static RouteResult findOptimalRoute(Graph graph, String start, String end,
                                               LocalDate date, TimeRange timeRange,
                                               RoadHistoryManager historyManager,
                                               TrafficModelCalculator modelCalculator) {

        int n = graph.getCityCount();
        CityNode[] cities = new CityNode[n];
        double[] dist = new double[n];
        boolean[] visited = new boolean[n];
        int[] prev = new int[n];

        // Initialize arrays
        for (int i = 0; i < n; i++) {
            cities[i] = graph.getCity(i);
            dist[i] = Double.POSITIVE_INFINITY;
            visited[i] = false;
            prev[i] = -1;
        }

        int startIdx = graph.getIndex(start);
        int endIdx = graph.getIndex(end);

        if (startIdx < 0 || endIdx < 0) {
            System.out.println("❌ Invalid start or end city: " + start + " → " + end);
            return new RouteResult(new CityNode[0]);
        }

        dist[startIdx] = 0.0;

        // Day-of-week wrapper can be reused for all edges
        DayOfWeekWrapper day = DayOfWeekWrapper.fromDate(date);

        // Dijkstra-like relaxation over all nodes
        for (int count = 0; count < n; count++) {
            int u = -1;
            double minDist = Double.POSITIVE_INFINITY;

            // Pick the closest unvisited city
            for (int i = 0; i < n; i++) {
                if (!visited[i] && dist[i] < minDist) {
                    minDist = dist[i];
                    u = i;
                }
            }

            if (u == -1) {
                break; // no more reachable nodes
            }

            visited[u] = true;

            // Optional small optimization: stop if we reached the destination
            if (u == endIdx) {
                break;
            }

            CityNode current = cities[u];
            if (current == null) {
                continue;
            }

            Road[] roads = current.getRoads();
            for (int i = 0; i < current.getRoadCount(); i++) {
                Road road = roads[i];
                CityNode neighbor = road.getDestination();
                int v = graph.getIndex(neighbor.getName());
                if (v < 0) {
                    continue;
                }

                // Canonical road name (same logic as elsewhere in the project)
                String currentName = current.getName();
                String neighborName = neighbor.getName();
                String roadName = currentName.compareTo(neighborName) < 0
                        ? currentName + "-" + neighborName
                        : neighborName + "-" + currentName;

                // Compute traffic-affected cost
                double modelValue = modelCalculator.calculateModelValue(
                        BASE_TRAFFIC_VALUE, day, timeRange
                );
                double prediction = historyManager.getPrediction(roadName, modelValue);
                double cost = road.getDistance() * (1 + prediction / 100.0);

                if (!visited[v] && dist[u] + cost < dist[v]) {
                    dist[v] = dist[u] + cost;
                    prev[v] = u;
                }
            }
        }

        // If destination is unreachable, return an empty path
        if (Double.isInfinite(dist[endIdx])) {
            System.out.println("⚠ No route found: " + start + " → " + end);
            return new RouteResult(new CityNode[0]);
        }

        // Reconstruct the path from end to start using the prev[] array
        int idx = endIdx;
        int length = 0;
        while (idx != -1) {
            length++;
            idx = prev[idx];
        }

        CityNode[] path = new CityNode[length];
        idx = endIdx;
        for (int i = length - 1; i >= 0; i--) {
            path[i] = cities[idx];
            idx = prev[idx];
        }

        return new RouteResult(path);
    }
}
