package com.vefa.traffic;

import java.time.LocalDate;

/**
 * Performs a Breadth-First Search (BFS) traversal starting from a given city,
 * generating synthetic traffic values for every reachable road and storing the
 * results inside the {@link RoadHistoryManager}.
 *
 * <p>This method is used to populate the model with historical traffic
 * information prior to running predictions.</p>
 */
public class BFS {

    // Base value used by the traffic model before coefficients are applied.
    private static final int BASE_TRAFFIC_VALUE = 100;

    private final Graph graph;
    private final RoadHistoryManager historyManager;
    private final TrafficModelCalculator modelCalculator;

    public BFS(Graph graph,
               RoadHistoryManager historyManager,
               TrafficModelCalculator modelCalculator) {
        this.graph = graph;
        this.historyManager = historyManager;
        this.modelCalculator = modelCalculator;
    }

    /**
     * Executes a BFS starting from the specified city and updates the traffic
     * history for all traversed roads. Traffic values are generated using the
     * selected day and time coefficients.
     *
     * @param startCity the origin city for BFS
     * @param date      the date for which historical values are being generated
     * @param day       the day-of-week traffic coefficient wrapper
     * @param time      the time-range traffic coefficient wrapper
     */
    public void predictFrom(String startCity, LocalDate date,
                            DayOfWeekWrapper day, TimeRange time) {

        int cityCount = graph.getCityCount();
        CityNode[] queue = new CityNode[cityCount];
        boolean[] visited = new boolean[cityCount];
        int front = 0;
        int rear = 0;

        CityNode start = graph.getCity(startCity);
        if (start == null) {
            System.out.println("❌ City not found: " + startCity);
            return;
        }

        int startIndex = graph.getIndex(start.getName());
        if (startIndex < 0) {
            System.out.println("❌ City index not found: " + startCity);
            return;
        }

        queue[rear++] = start;
        visited[startIndex] = true;

        while (front < rear) {
            CityNode current = queue[front++];
            String currentName = current.getName();

            for (int i = 0; i < current.getRoadCount(); i++) {
                Road road = current.getRoads()[i];
                CityNode neighbor = road.getDestination();
                String neighborName = neighbor.getName();

                // Canonical (alphabetical) road naming for consistency across project
                String roadName = currentName.compareTo(neighborName) < 0
                        ? currentName + "-" + neighborName
                        : neighborName + "-" + currentName;

                // Generate model value and update road history
                double modelValue = modelCalculator.calculateModelValue(
                        BASE_TRAFFIC_VALUE, day, time
                );

                historyManager.updateRoad(roadName, date, modelValue);
                double prediction = historyManager.getPrediction(roadName, modelValue);

                System.out.println("📊 " + roadName + " → Predicted: " + prediction);

                // BFS queue logic
                int neighborIndex = graph.getIndex(neighborName);
                if (neighborIndex >= 0 && !visited[neighborIndex]) {
                    queue[rear++] = neighbor;
                    visited[neighborIndex] = true;
                }
            }
        }
    }
}
