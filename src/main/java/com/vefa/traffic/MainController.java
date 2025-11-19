package com.vefa.traffic;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MainController {

    @FXML
    private ImageView mapImage;

    @FXML
    private Pane mapPane;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<TimeRange> timeCombo;

    @FXML
    private ListView<String> resultList;

    @FXML
    private ComboBox<String> roadCombo;

    @FXML
    private BarChart<String, Number> barChart;

    @FXML
    private Button findRouteButton;

    // Backend
    private Graph graph;
    private RoadHistoryManager historyManager;
    private TrafficModelCalculator modelCalculator;

    // City coordinates on the map (pixel positions)
    private Map<String, double[]> cityCoords = new HashMap<>();

    // Selected cities for route finding
    private String selectedStartCity = null;
    private String selectedEndCity = null;

    private static final int BASE_TRAFFIC_VALUE = 100;

    @FXML
    public void initialize() {
        // Load map image
        Image map = new Image(getClass().getResourceAsStream("turkey-map.png"));
        mapImage.setImage(map);

        initCityCoordinates();
        drawCities();

        // Time range combo
        timeCombo.getItems().addAll(TimeRange.values());
        timeCombo.getSelectionModel().selectFirst();

        // Backend setup
        graph = createGraph();
        historyManager = new RoadHistoryManager(100);
        modelCalculator = new TrafficModelCalculator();

        populateRoadComboBox();
    }

    /** Define city coordinates on the map. */
    private void initCityCoordinates() {
        cityCoords.put("İstanbul", new double[]{153, 202});
        cityCoords.put("Bursa",     new double[]{160, 258});
        cityCoords.put("Eskisehir", new double[]{255, 295});
        cityCoords.put("Ankara",    new double[]{350, 283});
        cityCoords.put("Samsun",    new double[]{530, 198});
        cityCoords.put("İzmir",     new double[]{50, 373});
        cityCoords.put("Antalya",   new double[]{225, 483});
        cityCoords.put("Adana",     new double[]{490, 478});
        cityCoords.put("Erzurum",   new double[]{800, 278});
        cityCoords.put("Şanlıurfa", new double[]{680, 478});
    }

    /** Draw city dots and labels on the map. */
    private void drawCities() {
        mapPane.getChildren().clear();

        for (var entry : cityCoords.entrySet()) {
            String cityName = entry.getKey();
            double[] coord = entry.getValue();

            Circle dot = new Circle(coord[0], coord[1], 12, Color.DARKBLUE);
            dot.setStroke(Color.WHITE);

            dot.setOnMouseClicked(e -> handleCityClick(cityName));

            Text label = new Text(coord[0] - 20, coord[1] - 15, cityName);
            label.setFill(Color.RED);
            label.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");

            mapPane.getChildren().addAll(dot, label);
        }
    }

    private void handleCityClick(String cityName) {
        if (selectedStartCity == null) {
            selectedStartCity = cityName;
            System.out.println("Start city selected: " + cityName);
        } else if (selectedEndCity == null) {
            selectedEndCity = cityName;
            System.out.println("End city selected: " + cityName);
        } else {
            // If both are already selected, reset and choose again
            selectedStartCity = cityName;
            selectedEndCity = null;
            System.out.println("Restarting selection. New start city: " + cityName);
        }
    }

    /** Build the graph of cities and roads. */
    private Graph createGraph() {
        Graph g = new Graph();

        for (String city : cityCoords.keySet()) {
            g.addCity(city);
        }

        g.addRoad("İstanbul", "Bursa", 150);
        g.addRoad("İstanbul", "Ankara", 440);
        g.addRoad("Bursa", "Eskisehir", 120);
        g.addRoad("Eskisehir", "Ankara", 200);
        g.addRoad("Ankara", "Samsun", 400);
        g.addRoad("İzmir", "Bursa", 350);
        g.addRoad("İzmir", "Antalya", 300);
        g.addRoad("Antalya", "Adana", 200);
        g.addRoad("Adana", "Ankara", 350);
        g.addRoad("Samsun", "Erzurum", 600);
        g.addRoad("Adana", "Şanlıurfa", 370);
        g.addRoad("Erzurum", "Şanlıurfa", 490);
        g.addRoad("Erzurum", "Ankara", 870);

        return g;
    }

    /** Fill roadCombo with all unique road names in the graph. */
    private void populateRoadComboBox() {
        for (CityNode city : graph.getCities()) {
            if (city == null) continue;

            for (int i = 0; i < city.getRoadCount(); i++) {
                Road road = city.getRoads()[i];
                CityNode dest = road.getDestination();

                String roadName = getRoadName(city, dest);

                if (!roadCombo.getItems().contains(roadName)) {
                    roadCombo.getItems().add(roadName);
                }
            }
        }
        if (!roadCombo.getItems().isEmpty()) {
            roadCombo.getSelectionModel().selectFirst();
        }
    }

    /** Returns a canonical road name like "CityA-CityB". */
    private String getRoadName(CityNode a, CityNode b) {
        return a.getName().compareTo(b.getName()) < 0
                ? a.getName() + "-" + b.getName()
                : b.getName() + "-" + a.getName();
    }

    @FXML
    protected void onSimulateClick() {
        // Clear map overlays (cities will be re-drawn)
        mapPane.getChildren().clear();
        resultList.getItems().clear();
        barChart.getData().clear();

        drawCities(); // draw base city dots & labels again

        LocalDate selectedDate = datePicker.getValue();
        TimeRange selectedTime = timeCombo.getValue();

        if (selectedDate == null || selectedTime == null) {
            System.out.println("❌ Please select a date and time range.");
            return;
        }

        LocalDate today = LocalDate.now();

        // Fill FIFO history for each road until the selected date
        for (CityNode city : graph.getCities()) {
            if (city == null) continue;

            for (int i = 0; i < city.getRoadCount(); i++) {
                Road road = city.getRoads()[i];
                CityNode dest = road.getDestination();
                String roadName = getRoadName(city, dest);

                for (LocalDate date = today; date.isBefore(selectedDate); date = date.plusDays(1)) {
                    DayOfWeekWrapper day = DayOfWeekWrapper.fromDate(date);
                    double modelVal = modelCalculator.calculateModelValue(BASE_TRAFFIC_VALUE, day, selectedTime);
                    historyManager.updateRoad(roadName, date, modelVal);
                }
            }
        }

        DayOfWeekWrapper selectedDay = DayOfWeekWrapper.fromDate(selectedDate);

        // Run BFS-based prediction from Istanbul
        BFS bfs = new BFS(graph, historyManager, modelCalculator);
        bfs.predictFrom("İstanbul", selectedDate, selectedDay, selectedTime);

        // Draw roads with predicted traffic colors & fill resultList
        drawTrafficOnMap(selectedDay, selectedTime, selectedDate);

        // Update bar chart for selected road
        updateBarChart(selectedDate, selectedTime);
    }

    /** Draw traffic lines and labels on the map + fill resultList. */
    private void drawTrafficOnMap(DayOfWeekWrapper selectedDay,
                                  TimeRange selectedTime,
                                  LocalDate selectedDate) {

        Set<String> drawnRoads = new HashSet<>();

        for (CityNode city : graph.getCities()) {
            if (city == null) continue;

            double[] fromCoord = cityCoords.get(city.getName());
            if (fromCoord == null) continue;

            for (int i = 0; i < city.getRoadCount(); i++) {
                Road road = city.getRoads()[i];
                CityNode dest = road.getDestination();
                String roadName = getRoadName(city, dest);

                if (!drawnRoads.add(roadName)) {
                    // already drawn
                    continue;
                }

                double[] toCoord = cityCoords.get(dest.getName());
                if (toCoord == null) continue;

                double modelVal = modelCalculator.calculateModelValue(BASE_TRAFFIC_VALUE, selectedDay, selectedTime);
                double prediction = historyManager.getPrediction(roadName, modelVal);

                Color color = colorForPrediction(prediction);

                Line line = new Line(fromCoord[0], fromCoord[1], toCoord[0], toCoord[1]);
                line.setStroke(color);
                line.setStrokeWidth(3);
                mapPane.getChildren().add(line);

                String formatted = String.format("%s → %.1f density", roadName, prediction);
                resultList.getItems().add(formatted);

                double midX = (fromCoord[0] + toCoord[0]) / 2;
                double midY = (fromCoord[1] + toCoord[1]) / 2;
                Text trafficLabel = new Text(midX, midY, String.format("%.0f", prediction));
                trafficLabel.setFill(Color.WHITE);
                trafficLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15;");
                mapPane.getChildren().add(trafficLabel);
            }
        }
    }

    /** Decide line color based on predicted density. */
    private Color colorForPrediction(double prediction) {
        Color darkerOrange = Color.rgb(200, 80, 0);

        if (prediction < 60) {
            return Color.LIGHTGREEN;
        } else if (prediction < 90) {
            return Color.YELLOW;
        } else if (prediction < 120) {
            return Color.ORANGE;
        } else if (prediction < 135) {
            return darkerOrange;
        } else {
            return Color.RED;
        }
    }

    /** Update bar chart for the currently selected road. */
    private void updateBarChart(LocalDate selectedDate, TimeRange selectedTime) {
        String selectedRoad = roadCombo.getValue();
        if (selectedRoad == null || selectedRoad.isEmpty()) {
            return;
        }

        LocalDate today = LocalDate.now();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(selectedRoad);

        for (LocalDate date = today; !date.isAfter(selectedDate); date = date.plusDays(1)) {
            DayOfWeekWrapper day = DayOfWeekWrapper.fromDate(date);
            double modelVal = modelCalculator.calculateModelValue(BASE_TRAFFIC_VALUE, day, selectedTime);

            if (date.isBefore(selectedDate)) {
                historyManager.updateRoad(selectedRoad, date, modelVal);
            }

            double prediction = historyManager.getPrediction(selectedRoad, modelVal);
            series.getData().add(new XYChart.Data<>(date.toString(), prediction));
        }

        barChart.getData().add(series);
    }

    @FXML
    private void onFindRouteClick() {
        if (selectedStartCity == null || selectedEndCity == null) {
            System.out.println("Start and end cities are not selected.");
            return;
        }

        System.out.println("📍 Calculating route: " + selectedStartCity + " → " + selectedEndCity);

        RouteResult result = RouteFinder.findOptimalRoute(
                graph,
                selectedStartCity,
                selectedEndCity,
                datePicker.getValue(),
                timeCombo.getValue(),
                historyManager,
                modelCalculator
        );

        // Safety checks
        if (result == null || result.isEmpty()) {
            System.out.println("No route found between " + selectedStartCity + " and " + selectedEndCity);
            return;
        }

        CityNode[] path = result.getPath();
        if (path.length < 2) {
            System.out.println("No valid route found.");
            return;
        }


        // Highlight the main route
        for (int i = 0; i < path.length - 1; i++) {
            double[] from = cityCoords.get(path[i].getName());
            double[] to = cityCoords.get(path[i + 1].getName());

            if (from == null || to == null) continue;

            Line routeLine = new Line(from[0], from[1], to[0], to[1]);
            routeLine.setStroke(Color.RED);
            routeLine.setStrokeWidth(5);
            mapPane.getChildren().add(routeLine);
        }

        // Reset selections
        selectedStartCity = null;
        selectedEndCity = null;
    }
}
